package com.example.data.local

import com.example.data.model.GoalCategory
import com.example.data.model.GoalEntity
import com.example.data.model.TaskEntity

object SeedData {

    fun defaultGoals(): List<GoalEntity> = listOf(
        GoalEntity(
            title = "Ship 3 Portfolio Projects",
            category = GoalCategory.CAREER.name,
            measurableTarget = "3 live projects & senior-level review",
            startingPoint = "Solid daily skills, no public case studies",
            deadline = "Sep 2027",
            weeklyHours = 3.0f,
            priorityRank = 1,
            isPostponed = false,
            q1Milestone = "Ship project #1 MVP + short write-up",
            q1Done = true,
            q2Milestone = "Launch project #2 with real user feedback",
            q3Milestone = "Publish project #3 & portfolio site",
            q4Milestone = "Present outcomes in annual review",
            fallbackTenMin = "Sketch one screen or write 3 bullet notes for the case study.",
            artKey = "growth"
        ),
        GoalEntity(
            title = "Sub-25m 5K & Strength",
            category = GoalCategory.HEALTH.name,
            measurableTarget = "3 workouts/wk & 5K under 25:00",
            startingPoint = "Occasional walks, ~30 min 5K pace",
            deadline = "Aug 2027",
            weeklyHours = 2.5f,
            priorityRank = 2,
            isPostponed = false,
            q1Milestone = "Build base: 3×30m runs/wk for 8 weeks",
            q2Milestone = "Run first timed 5K under 27:30",
            q3Milestone = "Complete local 5K race under 25:00",
            q4Milestone = "Maintain 2 strength + 2 easy runs/wk",
            fallbackTenMin = "10-minute brisk walk outside or 2 sets of squats & planks.",
            artKey = "vitality"
        ),
        GoalEntity(
            title = "Build €6,000 Safety Buffer",
            category = GoalCategory.FINANCE.name,
            measurableTarget = "Auto-save €400/mo & zero card debt",
            startingPoint = "€1,200 saved, manual tracking",
            deadline = "Dec 2027",
            weeklyHours = 1.5f,
            priorityRank = 3,
            isPostponed = false,
            q1Milestone = "Automate payday transfer & reach €2,400",
            q2Milestone = "Trim 3 unused subscriptions, hit €3,600",
            q3Milestone = "Review mid-year fees & reach €4,800",
            q4Milestone = "Lock €6,000 buffer & set 2028 split",
            fallbackTenMin = "Open banking app and categorize last 5 transactions.",
            artKey = "wealth"
        ),
        GoalEntity(
            title = "Publish 24 Short Essays",
            category = GoalCategory.CREATIVE.name,
            measurableTarget = "2 essays/month (24 total) & 500 readers",
            startingPoint = "Scattered phone notes, zero drafts",
            deadline = "Dec 2027",
            weeklyHours = 1.5f,
            priorityRank = 4,
            isPostponed = false,
            q1Milestone = "Pick core topic & publish first 6 essays",
            q2Milestone = "Build editing ritual & reach 12 essays",
            q3Milestone = "Share 2 guest pieces, pass 300 readers",
            q4Milestone = "Compile best 10 essays into mini-guide",
            fallbackTenMin = "Write one messy 100-word paragraph in your notes.",
            artKey = "growth"
        )
    )

    fun defaultTasks(goalIds: List<Long>): List<TaskEntity> {
        val careerId = goalIds.getOrNull(0)
        val healthId = goalIds.getOrNull(1)
        val financeId = goalIds.getOrNull(2)
        val creativeId = goalIds.getOrNull(3)

        return listOf(
            // Week 1 — Foundation
            TaskEntity(
                goalId = careerId,
                title = "Scope Project #1 problem statement & MVP checklist",
                weekNumber = 1,
                suggestedDay = "Mon",
                estimatedMinutes = 45,
                tenMinFallback = "List 3 user pain points in a single bullet note.",
                isCompleted = true,
                sortOrder = 1
            ),
            TaskEntity(
                goalId = healthId,
                title = "Easy Zone-2 walk/jog + ankle mobility",
                weekNumber = 1,
                suggestedDay = "Tue",
                estimatedMinutes = 35,
                tenMinFallback = "10-minute brisk walk right after lunch.",
                isCompleted = true,
                sortOrder = 2
            ),
            TaskEntity(
                goalId = financeId,
                title = "Audit last 30 days of spending & recurring bills",
                weekNumber = 1,
                suggestedDay = "Wed",
                estimatedMinutes = 45,
                tenMinFallback = "Cancel or flag just 1 unused subscription.",
                isCompleted = false,
                sortOrder = 3
            ),
            TaskEntity(
                goalId = careerId,
                title = "Build core clickable prototype for Project #1",
                weekNumber = 1,
                suggestedDay = "Thu",
                estimatedMinutes = 90,
                tenMinFallback = "Sketch the single main screen on paper.",
                isCompleted = false,
                sortOrder = 4
            ),
            TaskEntity(
                goalId = healthId,
                title = "Full-body bodyweight strength circuit",
                weekNumber = 1,
                suggestedDay = "Fri",
                estimatedMinutes = 30,
                tenMinFallback = "10 minutes: 3 rounds of push-ups, squats & plank.",
                isCompleted = false,
                sortOrder = 5
            ),
            TaskEntity(
                goalId = creativeId,
                title = "Brainstorm 10 essay prompts & pick #1",
                weekNumber = 1,
                suggestedDay = "Sat",
                estimatedMinutes = 45,
                tenMinFallback = "Write 3 raw headline ideas.",
                isCompleted = false,
                sortOrder = 6
            ),
            TaskEntity(
                goalId = financeId,
                title = "Schedule automated €400 payday savings transfer",
                weekNumber = 1,
                suggestedDay = "Sun",
                estimatedMinutes = 30,
                tenMinFallback = "Confirm your high-yield savings account number.",
                isCompleted = false,
                sortOrder = 7
            ),

            // Week 2 — Momentum
            TaskEntity(
                goalId = careerId,
                title = "Wire data persistence & primary flow for Project #1",
                weekNumber = 2,
                suggestedDay = "Mon",
                estimatedMinutes = 90,
                tenMinFallback = "Fix or finish one small function.",
                sortOrder = 1
            ),
            TaskEntity(
                goalId = healthId,
                title = "Interval run: 6×1 min faster, 2 min easy",
                weekNumber = 2,
                suggestedDay = "Tue",
                estimatedMinutes = 35,
                tenMinFallback = "10-minute dynamic stretch + fast walk.",
                sortOrder = 2
            ),
            TaskEntity(
                goalId = financeId,
                title = "Define 2027 monthly envelope targets",
                weekNumber = 2,
                suggestedDay = "Wed",
                estimatedMinutes = 35,
                tenMinFallback = "Write down your single top savings number.",
                sortOrder = 3
            ),
            TaskEntity(
                goalId = careerId,
                title = "Record 2-minute progress walkthrough video",
                weekNumber = 2,
                suggestedDay = "Thu",
                estimatedMinutes = 45,
                tenMinFallback = "Capture 2 screenshots and caption them.",
                sortOrder = 4
            ),
            TaskEntity(
                goalId = healthId,
                title = "Core stability & lower-body strength session",
                weekNumber = 2,
                suggestedDay = "Fri",
                estimatedMinutes = 35,
                tenMinFallback = "10 minutes of hip openers and glute bridges.",
                sortOrder = 5
            ),
            TaskEntity(
                goalId = creativeId,
                title = "Draft Essay #1 rough version (600 words)",
                weekNumber = 2,
                suggestedDay = "Sat",
                estimatedMinutes = 60,
                tenMinFallback = "Draft the opening hook paragraph only.",
                sortOrder = 6
            ),

            // Week 3 — Polish & Publish
            TaskEntity(
                goalId = careerId,
                title = "Polish UI details & fix edge cases on Project #1",
                weekNumber = 3,
                suggestedDay = "Mon",
                estimatedMinutes = 75,
                tenMinFallback = "Triage your top 3 polish items.",
                sortOrder = 1
            ),
            TaskEntity(
                goalId = healthId,
                title = "Steady 3.5 km conversational run",
                weekNumber = 3,
                suggestedDay = "Tue",
                estimatedMinutes = 40,
                tenMinFallback = "Walk 10 minutes at steady pace.",
                sortOrder = 2
            ),
            TaskEntity(
                goalId = financeId,
                title = "Renegotiate one recurring utility or phone bill",
                weekNumber = 3,
                suggestedDay = "Wed",
                estimatedMinutes = 30,
                tenMinFallback = "Compare one alternative plan online.",
                sortOrder = 3
            ),
            TaskEntity(
                goalId = creativeId,
                title = "Edit & publish Essay #1 with clean visual",
                weekNumber = 3,
                suggestedDay = "Thu",
                estimatedMinutes = 60,
                tenMinFallback = "Tighten the title and first 2 sentences.",
                sortOrder = 4
            ),
            TaskEntity(
                goalId = healthId,
                title = "Upper-body strength & shoulder mobility",
                weekNumber = 3,
                suggestedDay = "Sat",
                estimatedMinutes = 35,
                tenMinFallback = "10-minute wall slides & band pull-aparts.",
                sortOrder = 5
            ),

            // Week 4 — Review & Lock Rhythm
            TaskEntity(
                goalId = careerId,
                title = "Publish Project #1 case study & request 2 critiques",
                weekNumber = 4,
                suggestedDay = "Mon",
                estimatedMinutes = 75,
                tenMinFallback = "Send one quick feedback message to a peer.",
                sortOrder = 1
            ),
            TaskEntity(
                goalId = healthId,
                title = "Benchmark 5K check-in run (no pressure)",
                weekNumber = 4,
                suggestedDay = "Wed",
                estimatedMinutes = 40,
                tenMinFallback = "10-minute easy recovery jog or walk.",
                sortOrder = 2
            ),
            TaskEntity(
                goalId = financeId,
                title = "Month-1 net savings check-in & adjust buffer",
                weekNumber = 4,
                suggestedDay = "Thu",
                estimatedMinutes = 30,
                tenMinFallback = "Log current savings balance in one line.",
                sortOrder = 3
            ),
            TaskEntity(
                goalId = creativeId,
                title = "Outline Essay #2 & capture reader takeaways",
                weekNumber = 4,
                suggestedDay = "Sat",
                estimatedMinutes = 45,
                tenMinFallback = "Paste 3 bullet points from your notes app.",
                sortOrder = 4
            ),
            TaskEntity(
                goalId = careerId,
                title = "Plan Month-2 focus & archive finished tasks",
                weekNumber = 4,
                suggestedDay = "Sun",
                estimatedMinutes = 30,
                tenMinFallback = "Pick your #1 priority for next Monday.",
                sortOrder = 5
            )
        )
    }
}
