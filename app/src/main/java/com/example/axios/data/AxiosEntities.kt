package com.example.axios.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "constituents")
data class ConstituentEntity(
    @PrimaryKey val id: String,
    val name: String,
    val sourceOrigin: String,
    val provenanceNote: String,
    val sourceCode: String,
    val language: String,
    val intentSummary: String,
    val gate: Int,
    val line: Int,
    val color: Int,
    val tone: Int,
    val base: Int,
    val isSynthesized: Boolean,
    val parentIdsCsv: String,
    val verifiedExecutions: Int,
    val lastOutput: String,
    val humanValueScore: Double,
    val createdAtEpochMs: Long
)

@Entity(tableName = "production_rules")
data class ProductionRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ruleText: String,
    val sourceDomain: String,
    val valueReward: Double,
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "twin_profile")
data class TwinProfileEntity(
    @PrimaryKey val id: Int = 1,
    val humanName: String,
    val birthSeed: String,
    val objectivesCsv: String
)
