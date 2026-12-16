package com.example.axios.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R

object AxiosRoutes {
    const val OBSERVATORY = "observatory"
    const val INGEST = "ingest"
    const val REALITY = "reality"
    const val FANTASY = "fantasy"
    const val TWIN_TESTS = "twin_tests"
}

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navDestinations = listOf(
    NavDestination(AxiosRoutes.OBSERVATORY, R.string.nav_observatory, Icons.Filled.Hub, Icons.Outlined.Hub, "nav_observatory"),
    NavDestination(AxiosRoutes.INGEST, R.string.nav_ingest, Icons.Filled.Code, Icons.Outlined.Code, "nav_ingest"),
    NavDestination(AxiosRoutes.REALITY, R.string.nav_reality, Icons.Filled.Layers, Icons.Outlined.Layers, "nav_reality"),
    NavDestination(AxiosRoutes.FANTASY, R.string.nav_fantasy, Icons.Filled.AutoFixHigh, Icons.Outlined.AutoFixHigh, "nav_fantasy"),
    NavDestination(AxiosRoutes.TWIN_TESTS, R.string.nav_twin, Icons.Filled.Fingerprint, Icons.Outlined.Fingerprint, "nav_twin")
)

@Composable
fun AxiosApp(viewModel: AxiosViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AxiosRoutes.OBSERVATORY

    val constituents by viewModel.constituents.collectAsStateWithLifecycle()
    val rules by viewModel.productionRules.collectAsStateWithLifecycle()
    val twin by viewModel.digitalTwin.collectAsStateWithLifecycle()
    val selectedId by viewModel.selectedConstituentId.collectAsStateWithLifecycle()
    val lastIngested by viewModel.lastIngested.collectAsStateWithLifecycle()
    val lastExecution by viewModel.lastExecution.collectAsStateWithLifecycle()
    val lastAnalogy by viewModel.lastAnalogy.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val encounterIdx by viewModel.selectedEncounterIndex.collectAsStateWithLifecycle()
    val encounterControls by viewModel.encounterControls.collectAsStateWithLifecycle()
    val encounterEval by viewModel.encounterEvaluation.collectAsStateWithLifecycle()
    val acceptanceTests by viewModel.acceptanceTests.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    val navigateTo: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        navDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(id = dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        navDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            val label = stringResource(id = dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AxiosRoutes.OBSERVATORY,
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 840.dp)
                        .align(Alignment.Top)
                ) {
                    composable(AxiosRoutes.OBSERVATORY) {
                        ObservatoryScreen(
                            constituents = constituents,
                            rules = rules,
                            twin = twin,
                            auditItems = viewModel.auditItems,
                            onNavigateToIngest = { navigateTo(AxiosRoutes.INGEST) },
                            onNavigateToReality = { id ->
                                viewModel.selectConstituent(id)
                                navigateTo(AxiosRoutes.REALITY)
                            },
                            onNavigateToTests = { navigateTo(AxiosRoutes.TWIN_TESTS) }
                        )
                    }
                    composable(AxiosRoutes.INGEST) {
                        IngestScreen(
                            lastIngested = lastIngested,
                            lastExecution = lastExecution,
                            isBusy = isBusy,
                            onImportUri = { uri -> viewModel.importFile(uri) },
                            onFetchUrl = { url -> viewModel.fetchUrl(url) },
                            onIngestSource = { name, code, hint ->
                                viewModel.ingestPastedSource(name, code, hint)
                            },
                            onExecuteConstituent = { c ->
                                val fn = c.analysis.functions.firstOrNull()
                                val defaults = List(fn?.params?.size ?: 2) { idx -> (idx + 5).toString() }
                                viewModel.executeConstituentFunction(c, fn?.name, defaults)
                            },
                            onSynthesizeMissing = { cap -> viewModel.synthesizeMissingCapability(cap) },
                            onOpenInReality = { id ->
                                viewModel.selectConstituent(id)
                                navigateTo(AxiosRoutes.REALITY)
                            }
                        )
                    }
                    composable(AxiosRoutes.REALITY) {
                        RealityScreen(
                            constituents = constituents,
                            selectedId = selectedId,
                            isBusy = isBusy,
                            lastExecution = lastExecution,
                            lastAnalogy = lastAnalogy,
                            onSelectConstituent = { id -> viewModel.selectConstituent(id) },
                            onExecuteFunction = { c, fn, args ->
                                viewModel.executeConstituentFunction(c, fn, args)
                            },
                            onSynthesizeAnalogy = { a, b, c ->
                                viewModel.synthesizeAnalogy(a, b, c)
                            },
                            onDeleteConstituent = { id -> viewModel.deleteConstituent(id) }
                        )
                    }
                    composable(AxiosRoutes.FANTASY) {
                        FantasyScreen(
                            encounters = viewModel.fantasyEncounters,
                            selectedIndex = encounterIdx,
                            controls = encounterControls,
                            evaluation = encounterEval,
                            retainedRules = rules,
                            onSelectEncounter = { idx -> viewModel.selectFantasyEncounter(idx) },
                            onControlChange = { cIdx, v -> viewModel.updateFantasyControl(cIdx, v) },
                            onRetainDiscovery = { viewModel.retainSolvedFantasyDiscovery() }
                        )
                    }
                    composable(AxiosRoutes.TWIN_TESTS) {
                        TwinAndTestsScreen(
                            twin = twin,
                            acceptanceTests = acceptanceTests,
                            onUpdateTwinProfile = { n, b, o -> viewModel.updateTwinProfile(n, b, o) },
                            onRunAcceptanceTests = { viewModel.runAllAcceptanceTests() }
                        )
                    }
                }
            }
        }
    }
}
