package com.example.axios.engine

import org.mozilla.javascript.Context
import org.mozilla.javascript.Function
import org.mozilla.javascript.Scriptable
import kotlin.math.pow

/**
 * Genuine source analyzer and local JavaScript / Python-subset / Formula execution runtime.
 * Uses Mozilla Rhino (optimizationLevel = -1 for Android ART & JVM compatibility)
 * to execute actual functions without any LLM or mocked return values.
 */
object SourceIngestionAndJsRuntime {

    private val jsFuncRegex = Regex(
        """(?:export\s+(?:default\s+)?)?(?:async\s+)?function\s+([a-zA-Z_$][a-zA-Z0-9_$]*)\s*\(([^)]*)\)"""
    )
    private val jsArrowRegex = Regex(
        """(?:export\s+)?(?:const|let|var)\s+([a-zA-Z_$][a-zA-Z0-9_$]*)\s*=\s*(?:async\s+)?\(([^)]*)\)\s*=>"""
    )
    private val pyFuncRegex = Regex("""def\s+([a-zA-Z_][a-zA-Z0-9_]*)\s*\(([^)]*)\)""")
    private val importRegex = Regex(
        """(?:import\s+[\s\S]*?\s+from\s+['"]([^'"]+)['"]|require\(\s*['"]([^'"]+)['"]\s*\)|^import\s+([a-zA-Z0-9_.]+)|^from\s+([a-zA-Z0-9_.]+)\s+import)""",
        RegexOption.MULTILINE
    )
    private val formulaRegex = Regex("""([a-zA-Z_][a-zA-Z0-9_]*\s*=\s*[^;\n]+)""")
    private val mathVarRegex = Regex("""\b([a-zA-Z_][a-zA-Z0-9_]*)\b""")

    fun analyzeSource(
        sourceName: String,
        sourceCode: String,
        intentHint: String = "",
        languageHint: String? = null
    ): AnalyzedArtifact {
        val ext = sourceName.substringAfterLast('.', "").lowercase()
        val lang = when {
            ext in setOf("js", "mjs", "cjs") -> "JavaScript"
            ext == "py" -> "Python"
            ext in setOf("html", "htm") -> "HTML/JS"
            ext in setOf("md", "txt") -> "Markdown/Spec"
            ext == "json" -> "JSON"
            !languageHint.isNullOrBlank() -> languageHint
            "<script" in sourceCode.lowercase() -> "HTML/JS"
            pyFuncRegex.containsMatchIn(sourceCode) -> "Python"
            "function " in sourceCode || "=>" in sourceCode -> "JavaScript"
            else -> "Specification"
        }

        val effectiveScript = if (lang == "HTML/JS") extractScriptTags(sourceCode) else sourceCode

        val functions = mutableListOf<ExecutableFunctionSpec>()
        if (lang == "Python") {
            pyFuncRegex.findAll(sourceCode).forEach { m ->
                val params = m.groupValues[2].split(",")
                    .map { it.trim().substringBefore(":").substringBefore("=").trim() }
                    .filter { it.isNotEmpty() && it != "self" && it != "cls" }
                functions.add(ExecutableFunctionSpec(m.groupValues[1], params, "Python Return", "Python"))
            }
        } else {
            jsFuncRegex.findAll(effectiveScript).forEach { m ->
                val params = m.groupValues[2].split(",").map { it.trim() }.filter { it.isNotEmpty() }
                functions.add(ExecutableFunctionSpec(m.groupValues[1], params, "JS Return", "JavaScript"))
            }
            jsArrowRegex.findAll(effectiveScript).forEach { m ->
                val params = m.groupValues[2].split(",").map { it.trim() }.filter { it.isNotEmpty() }
                if (functions.none { it.name == m.groupValues[1] }) {
                    functions.add(ExecutableFunctionSpec(m.groupValues[1], params, "JS Return", "JavaScript"))
                }
            }
        }

        val dependencies = importRegex.findAll(sourceCode)
            .mapNotNull { m -> (1..4).firstNotNullOfOrNull { idx -> m.groupValues[idx].takeIf { it.isNotBlank() } } }
            .distinct()
            .toList()

        val formulas = formulaRegex.findAll(sourceCode)
            .map { it.groupValues[1].trim() }
            .filter { line ->
                line.length in 5..120 &&
                    (line.contains("+") || line.contains("-") || line.contains("*") ||
                        line.contains("^") || line.contains("xnor", true) || line.contains("hamming", true))
            }
            .distinct()
            .take(8)
            .toList()

        val qualities = buildList {
            if (functions.isNotEmpty()) add("Executable (${functions.size} functions)")
            if (formulas.isNotEmpty()) add("Mathematical (${formulas.size} expressions)")
            if (dependencies.isNotEmpty()) add("Dependent (${dependencies.size} imports)")
            if ("xnor" in sourceCode.lowercase() || "hamming" in sourceCode.lowercase()) add("Boolean ATO Resonance")
            if ("human design" in sourceCode.lowercase() || "gate" in sourceCode.lowercase()) add("Ontological Addressing")
            if ("world" in sourceCode.lowercase() || "ecosystem" in sourceCode.lowercase()) add("World / Reality Manifold")
            if (isEmpty()) add("Declarative / Knowledge Artifact")
        }

        val missing = mutableListOf<String>()
        if ("TODO" in sourceCode || "FIXME" in sourceCode || "throw new Error(\"Not implemented" in sourceCode) {
            missing.add("incomplete_implementation_marker")
        }
        dependencies.forEach { dep ->
            val shortName = dep.substringAfterLast('/').substringBeforeLast('.')
            if (shortName.isNotBlank() && functions.none { it.name.equals(shortName, ignoreCase = true) }) {
                missing.add("external_dependency:$shortName")
            }
        }
        if (functions.isEmpty() && formulas.isEmpty()) {
            missing.add("executable_entry_point")
        }

        val inputs = functions.flatMap { it.params }.distinct()
        val outputs = if (functions.isNotEmpty()) listOf("Computed JSON / Numeric Output") else listOf("Structured Ontology")
        val requirements = dependencies.map { "Requires $it" } +
            if (functions.isNotEmpty()) listOf("JS/Formula Runtime") else listOf("Knowledge Indexing")

        val summary = intentHint.ifBlank {
            when {
                functions.isNotEmpty() -> "$lang module providing ${functions.joinToString(", ") { it.name }}"
                formulas.isNotEmpty() -> "Mathematical specification with ${formulas.size} formulas"
                else -> "Ingested artifact ($sourceName, ${sourceCode.lines().size} lines)"
            }
        }

        return AnalyzedArtifact(
            sourceName = sourceName,
            detectedLanguage = lang,
            constituentQualities = qualities,
            functions = functions,
            dependencies = dependencies,
            inputs = inputs,
            outputs = outputs,
            requirements = requirements,
            missingCapabilities = missing.distinct(),
            detectedFormulas = formulas,
            intentSummary = summary
        )
    }

    fun executeJavaScript(
        sourceCode: String,
        functionName: String?,
        args: List<Any?>
    ): ExecutionResult {
        val start = System.currentTimeMillis()
        val logs = mutableListOf<String>()
        val normalized = normalizeEsModuleToRhino(extractScriptTags(sourceCode))

        val cx = Context.enter()
        return try {
            cx.isInterpretedMode = true // Interpreted mode required on Android ART
            cx.languageVersion = Context.VERSION_ES6
            cx.wrapFactory.isJavaPrimitiveWrap = false
            val scope: Scriptable = cx.initSafeStandardObjects()

            // Attach real console.log / console.warn / console.error capture
            val consoleObj = cx.newObject(scope)
            val logFn = object : org.mozilla.javascript.BaseFunction() {
                override fun call(
                    cx: Context?,
                    scope: Scriptable?,
                    thisObj: Scriptable?,
                    args: Array<out Any?>?
                ): Any {
                    val line = args?.joinToString(" ") { Context.toString(it) } ?: ""
                    logs.add(line)
                    return org.mozilla.javascript.Undefined.instance
                }
            }
            consoleObj.put("log", consoleObj, logFn)
            consoleObj.put("warn", consoleObj, logFn)
            consoleObj.put("error", consoleObj, logFn)
            scope.put("console", scope, consoleObj)

            val evalResult = cx.evaluateString(scope, normalized, "axios_runtime.js", 1, null)

            val resultStr = if (!functionName.isNullOrBlank()) {
                val fnObj = scope.get(functionName, scope)
                if (fnObj is Function) {
                    val jsArgs = args.map { Context.javaToJS(it, scope) }.toTypedArray()
                    val callResult = fnObj.call(cx, scope, scope, jsArgs)
                    formatJsValue(cx, scope, callResult)
                } else {
                    return ExecutionResult(
                        success = false,
                        output = "",
                        logs = logs,
                        durationMs = System.currentTimeMillis() - start,
                        errorMessage = "Function '$functionName' not found in scope"
                    )
                }
            } else {
                formatJsValue(cx, scope, evalResult)
            }

            val finalOutput = if (resultStr == "undefined" && logs.isNotEmpty()) {
                logs.joinToString("\n")
            } else {
                resultStr
            }

            ExecutionResult(
                success = true,
                output = finalOutput,
                logs = logs,
                durationMs = System.currentTimeMillis() - start
            )
        } catch (t: Throwable) {
            ExecutionResult(
                success = false,
                output = "",
                logs = logs,
                durationMs = System.currentTimeMillis() - start,
                errorMessage = t.message ?: t::class.java.simpleName
            )
        } finally {
            Context.exit()
        }
    }

    /**
     * Transpiles and executes pure computational Python functions (arithmetic, bitwise, loops, dicts)
     * inside the deterministic Rhino runtime so .py constituents genuinely execute on device.
     */
    fun executePythonSubset(
        sourceCode: String,
        functionName: String?,
        args: List<Any?>
    ): ExecutionResult {
        val jsTranslated = transpilePythonSubsetToJs(sourceCode)
        return executeJavaScript(jsTranslated, functionName, args)
    }

    private fun transpilePythonSubsetToJs(py: String): String {
        val out = StringBuilder()
        out.appendLine("function len(x) { return x && x.length !== undefined ? x.length : Object.keys(x || {}).length; }")
        out.appendLine("function int(x) { return parseInt(x, 10) || 0; }")
        out.appendLine("function float(x) { return Number(x) || 0; }")
        out.appendLine("function str(x) { return String(x); }")
        out.appendLine("function abs(x) { return Math.abs(x); }")
        out.appendLine("function min() { return Math.min.apply(null, arguments); }")
        out.appendLine("function max() { return Math.max.apply(null, arguments); }")
        out.appendLine("function print() { console.log.apply(console, arguments); }")

        val indentStack = ArrayDeque<Int>()
        indentStack.addLast(0)

        for (rawLine in py.lines()) {
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue
            if (trimmed.startsWith("import ") || trimmed.startsWith("from ")) continue

            val indent = rawLine.takeWhile { it == ' ' }.length
            while (indentStack.size > 1 && indent < indentStack.last()) {
                indentStack.removeLast()
                out.appendLine("}")
            }

            var stmt = trimmed
                .replace(Regex("""\band\b"""), "&&")
                .replace(Regex("""\bor\b"""), "||")
                .replace(Regex("""\bnot\b"""), "!")
                .replace(Regex("""\bTrue\b"""), "true")
                .replace(Regex("""\bFalse\b"""), "false")
                .replace(Regex("""\bNone\b"""), "null")
                .replace("//", "/")

            when {
                stmt.startsWith("def ") && stmt.endsWith(":") -> {
                    val header = stmt.removePrefix("def ").removeSuffix(":").trim()
                    val fnName = header.substringBefore("(").trim()
                    val params = header.substringAfter("(").substringBeforeLast(")")
                        .split(",")
                        .map { it.trim().substringBefore(":").trim() }
                        .filter { it.isNotEmpty() && it != "self" && it != "cls" }
                        .joinToString(", ")
                    out.appendLine("function $fnName($params) {")
                    indentStack.addLast(indent + 1)
                }
                stmt.startsWith("if ") && stmt.endsWith(":") -> {
                    val cond = stmt.removePrefix("if ").removeSuffix(":").trim()
                    out.appendLine("if ($cond) {")
                    indentStack.addLast(indent + 1)
                }
                stmt.startsWith("elif ") && stmt.endsWith(":") -> {
                    val cond = stmt.removePrefix("elif ").removeSuffix(":").trim()
                    out.appendLine("else if ($cond) {")
                    indentStack.addLast(indent + 1)
                }
                stmt == "else:" -> {
                    out.appendLine("else {")
                    indentStack.addLast(indent + 1)
                }
                stmt.startsWith("while ") && stmt.endsWith(":") -> {
                    val cond = stmt.removePrefix("while ").removeSuffix(":").trim()
                    out.appendLine("while ($cond) {")
                    indentStack.addLast(indent + 1)
                }
                stmt.startsWith("for ") && " in range(" in stmt && stmt.endsWith(":") -> {
                    val varName = stmt.removePrefix("for ").substringBefore(" in range(").trim()
                    val rangeArg = stmt.substringAfter("in range(").substringBeforeLast(")").trim()
                    val parts = rangeArg.split(",").map { it.trim() }
                    val startExpr = if (parts.size >= 2) parts[0] else "0"
                    val endExpr = if (parts.size >= 2) parts[1] else parts[0]
                    out.appendLine("for (var $varName = $startExpr; $varName < $endExpr; $varName++) {")
                    indentStack.addLast(indent + 1)
                }
                else -> {
                    if (Regex("""^[a-zA-Z_][a-zA-Z0-9_]*\s*=\s*[^=]""").containsMatchIn(stmt) &&
                        !stmt.startsWith("return ")
                    ) {
                        stmt = "var $stmt"
                    }
                    out.appendLine("$stmt;")
                }
            }
        }
        while (indentStack.size > 1) {
            indentStack.removeLast()
            out.appendLine("}")
        }
        return out.toString()
    }

    fun extractFormulaVariables(formula: String): List<String> {
        val rhs = if ("=" in formula) formula.substringAfter("=") else formula
        return mathVarRegex.findAll(rhs)
            .map { it.groupValues[1] }
            .filter { it !in setOf("xnor", "hamming", "sin", "cos", "abs", "min", "max") }
            .distinct()
            .toList()
    }

    private fun formatJsValue(cx: Context, scope: Scriptable, value: Any?): String {
        if (value == null || value === org.mozilla.javascript.Undefined.instance) {
            return "undefined"
        }
        return try {
            val jsonObj = scope.get("JSON", scope) as? Scriptable
            val stringify = jsonObj?.get("stringify", jsonObj) as? Function
            val serialized = stringify?.call(cx, scope, jsonObj, arrayOf(value, null, 2))
            val str = Context.toString(serialized)
            if (str == "undefined") Context.toString(value) else str
        } catch (_: Throwable) {
            Context.toString(value)
        }
    }

    private fun normalizeEsModuleToRhino(code: String): String {
        return code
            .replace(Regex("""^\s*import\s+[\s\S]*?\s+from\s+['"][^'"]+['"];?\s*$""", RegexOption.MULTILINE), "// stripped import")
            .replace(Regex("""^\s*import\s+['"][^'"]+['"];?\s*$""", RegexOption.MULTILINE), "// stripped import")
            .replace(Regex("""^\s*export\s*\{[\s\S]*?\};?\s*$""", RegexOption.MULTILINE), "// stripped export block")
            .replace(Regex("""\bexport\s+default\s+(?=function\b)"""), "")
            .replace(Regex("""\bexport\s+default\s+"""), "var __defaultExport = ")
            .replace(Regex("""\bexport\s+(?=(async\s+)?function\b|const\b|let\b|var\b|class\b)"""), "")
            .replace(Regex("""\bconst\s+"""), "var ")
            .replace(Regex("""\blet\s+"""), "var ")
    }

    private fun extractScriptTags(raw: String): String {
        if (!raw.contains("<script", ignoreCase = true)) return raw
        val regex = Regex("""<script[^>]*>([\s\S]*?)</script>""", RegexOption.IGNORE_CASE)
        val scripts = regex.findAll(raw).map { it.groupValues[1].trim() }.filter { it.isNotEmpty() }.toList()
        return if (scripts.isNotEmpty()) scripts.joinToString("\n\n") else raw
    }

    /**
     * Pure Kotlin deterministic math expression evaluator (supports +, -, *, /, ^, parentheses, variables).
     */
    fun evaluateFormula(expression: String, vars: Map<String, Double>): Double {
        val rhs = if ("=" in expression) expression.substringAfter("=").trim() else expression.trim()
        val tokens = tokenizeMath(rhs)
        val parser = MathParser(tokens, vars)
        return parser.parseExpression()
    }

    private fun tokenizeMath(expr: String): List<String> {
        val out = mutableListOf<String>()
        var i = 0
        while (i < expr.length) {
            val c = expr[i]
            when {
                c.isWhitespace() -> i++
                c.isDigit() || c == '.' -> {
                    val start = i
                    while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) i++
                    out.add(expr.substring(start, i))
                }
                c.isLetter() || c == '_' -> {
                    val start = i
                    while (i < expr.length && (expr[i].isLetterOrDigit() || expr[i] == '_')) i++
                    out.add(expr.substring(start, i))
                }
                c in "+-*/^()" -> {
                    out.add(c.toString())
                    i++
                }
                else -> i++
            }
        }
        return out
    }

    private class MathParser(
        private val tokens: List<String>,
        private val vars: Map<String, Double>
    ) {
        private var pos = 0

        fun parseExpression(): Double {
            var left = parseTerm()
            while (pos < tokens.size && (tokens[pos] == "+" || tokens[pos] == "-")) {
                val op = tokens[pos++]
                val right = parseTerm()
                left = if (op == "+") left + right else left - right
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parsePower()
            while (pos < tokens.size && (tokens[pos] == "*" || tokens[pos] == "/")) {
                val op = tokens[pos++]
                val right = parsePower()
                left = if (op == "*") left * right else if (right != 0.0) left / right else 0.0
            }
            return left
        }

        private fun parsePower(): Double {
            val base = parseFactor()
            if (pos < tokens.size && tokens[pos] == "^") {
                pos++
                val exp = parsePower()
                return base.pow(exp)
            }
            return base
        }

        private fun parseFactor(): Double {
            if (pos >= tokens.size) return 0.0
            val tok = tokens[pos]
            return when {
                tok == "-" -> {
                    pos++
                    -parseFactor()
                }
                tok == "(" -> {
                    pos++
                    val v = parseExpression()
                    if (pos < tokens.size && tokens[pos] == ")") pos++
                    v
                }
                tok.toDoubleOrNull() != null -> {
                    pos++
                    tok.toDouble()
                }
                else -> {
                    pos++
                    vars[tok] ?: 0.0
                }
            }
        }
    }
}
