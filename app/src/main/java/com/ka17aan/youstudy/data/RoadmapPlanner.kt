package com.ka17aan.youstudy.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class RoadmapItem(
    val order: Int,
    val chapter: SyllabusChapter,
    val startDateLabel: String,
    val endDateLabel: String,
    val allocatedDays: Int,
    val phaseLabel: String,
    val isCurrent: Boolean,
    val isDone: Boolean,
    val isRevisionBlock: Boolean = false
)

object RoadmapPlanner {
    private val displayFmt = SimpleDateFormat("dd MMM", Locale.US)

    fun buildRoadmap(
        chapters: List<SyllabusChapter>,
        completedIds: Set<String>,
        totalDaysLeft: Int
    ): List<RoadmapItem> {
        if (chapters.isEmpty()) return emptyList()
        val safeDays = totalDaysLeft.coerceAtLeast(1)
        val pending = chapters.filter { !completedIds.contains(it.id) }
        val completed = chapters.filter { completedIds.contains(it.id) }

        val revisionDays = when {
            safeDays >= 25 -> (safeDays * 0.2).toInt().coerceIn(5, 14)
            safeDays >= 10 -> 3
            safeDays >= 4 -> 1
            else -> 0
        }
        val studyDays = (safeDays - revisionDays).coerceAtLeast(1)
        val result = mutableListOf<RoadmapItem>()
        var order = 1

        // Show already completed chapters cleanly at top
        completed.forEach { ch ->
            result.add(
                RoadmapItem(
                    order = order++,
                    chapter = ch,
                    startDateLabel = "Done",
                    endDateLabel = "Done",
                    allocatedDays = 0,
                    phaseLabel = "Completed • Keep Revising",
                    isCurrent = false,
                    isDone = true
                )
            )
        }

        val cal = Calendar.getInstance()
        val pendingCount = pending.size
        if (pendingCount > 0) {
            val baseDaysPerCh = studyDays / pendingCount
            val extraDays = studyDays % pendingCount

            pending.forEachIndexed { idx, ch ->
                val daysForCh = if (baseDaysPerCh == 0) {
                    1
                } else {
                    baseDaysPerCh + if (idx < extraDays) 1 else 0
                }
                val startStr = displayFmt.format(cal.time)
                val endCal = (cal.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, (daysForCh - 1).coerceAtLeast(0))
                }
                val endStr = displayFmt.format(endCal.time)

                val phase = when {
                    daysForCh >= 4 -> "Day 1–2: Concept • Day 3: Practice • Day $daysForCh: Test"
                    daysForCh == 3 -> "Day 1: Concept • Day 2: Practice • Day 3: PYQs"
                    daysForCh == 2 -> "Day 1: Concept • Day 2: Practice + MCQs"
                    else -> "One-Shot + Important Formula Practice"
                }

                result.add(
                    RoadmapItem(
                        order = order++,
                        chapter = ch,
                        startDateLabel = startStr,
                        endDateLabel = endStr,
                        allocatedDays = daysForCh,
                        phaseLabel = phase,
                        isCurrent = idx == 0,
                        isDone = false
                    )
                )

                if (baseDaysPerCh > 0 || (idx + 1) % 2 == 0) {
                    cal.add(Calendar.DAY_OF_YEAR, daysForCh)
                }
            }
        }

        if (revisionDays > 0) {
            val revStart = displayFmt.format(cal.time)
            val revEndCal = (cal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, (revisionDays - 1).coerceAtLeast(0))
            }
            val revEnd = displayFmt.format(revEndCal.time)
            result.add(
                RoadmapItem(
                    order = order,
                    chapter = SyllabusChapter(
                        id = "rev_block",
                        className = chapters.first().className,
                        board = chapters.first().board,
                        subject = chapters.first().subject,
                        chapterName = "Final Revision, PYQs & Full Mock Papers",
                        weightageNote = "Generate PDF tests in Recall tab & analyze weak chapters"
                    ),
                    startDateLabel = revStart,
                    endDateLabel = revEnd,
                    allocatedDays = revisionDays,
                    phaseLabel = "Full Mock Tests • Formula Vault • Error Log",
                    isCurrent = pending.isEmpty(),
                    isDone = false,
                    isRevisionBlock = true
                )
            )
        }

        return result
    }
}
