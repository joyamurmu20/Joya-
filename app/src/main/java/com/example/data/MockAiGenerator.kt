package com.example.data

import com.example.model.CreatorTool
import com.example.model.GeneratedDraft
import java.util.Locale

object MockAiGenerator {

    fun generateStory(
        rawPrompt: String,
        genre: String,
        length: String,
        variation: Int = 0
    ): GeneratedDraft {
        val topic = rawPrompt.trim().ifEmpty { "a midnight radio host hearing tomorrow's skyline" }
        val cleanTitle = toTitleSnippet(topic, "Story Draft")
        val hooks = listOf(
            "The clock struck 2:14 AM when the first impossible clue appeared.",
            "Everyone in the district slept through the exact moment the rules changed.",
            "It started as an ordinary evening—until a quiet hum shook the window glass."
        )
        val twists = listOf(
            "The voice guiding them forward turns out to be a message they recorded one year ahead.",
            "The lock they fought to open was never keeping them out; it was protecting their future self.",
            "Every tiny detour in the chapter snaps together like coordinates on a hidden city map."
        )
        val hook = hooks[variation % hooks.size]
        val twist = twists[(variation + 1) % twists.size]
        val wordGoal = when (length) {
            "Short" -> "250 words • 90-second read"
            "Long" -> "950 words • 4-minute read"
            else -> "550 words • 2.5-minute read"
        }

        val body = buildString {
            appendLine("STORY TITLE")
            appendLine("“Echoes of $cleanTitle”")
            appendLine()
            appendLine("FORMAT & GENRE")
            appendLine("$genre • $wordGoal")
            appendLine()
            appendLine("OPENING HOOK")
            appendLine("$hook Centered around $topic, the protagonist discovers a fragile rhythm hidden beneath the noise of the city—something no one else notices until the lights flicker lavender.")
            appendLine()
            appendLine("RISING ACTION")
            appendLine("Across three brisk beats, the stakes escalate:")
            appendLine("• Beat 1: A mysterious detail connected to $topic disrupts the usual routine.")
            appendLine("• Beat 2: A skeptical ally insists it is coincidence—until they hear the pattern repeat.")
            appendLine("• Beat 3: Racing before sunrise, the lead follows the signal to an overlooked rooftop overlooking the bay.")
            appendLine()
            appendLine("PLOT TWIST")
            appendLine(twist)
            appendLine()
            appendLine("CLOSING IMAGE")
            appendLine("As dawn turns the navy horizon violet, one final note glows softly on the console: a reminder that the story has only just begun.")
        }.trim()

        return GeneratedDraft(
            tool = CreatorTool.STORY,
            title = "Echoes of $cleanTitle",
            prompt = topic,
            optionsSummary = "$genre • $length",
            content = body
        )
    }

    fun generateScript(
        rawPrompt: String,
        format: String,
        tone: String,
        variation: Int = 0
    ): GeneratedDraft {
        val topic = rawPrompt.trim().ifEmpty { "smartphone camera habits that look cinematic" }
        val shortTopic = toTitleSnippet(topic, "Video Script")
        val openers = listOf(
            "Stop scrolling—most creators miss this single shift with $topic.",
            "I tested a dead-simple approach to $topic, and the difference showed up in ten seconds.",
            "If your content around $topic feels flat, try changing this one move first."
        )
        val opener = openers[variation % openers.size]

        val body = buildString {
            appendLine("SCRIPT CONCEPT")
            appendLine("$shortTopic ($format)")
            appendLine()
            appendLine("TONE & DELIVERY")
            appendLine("$tone • Target pacing: brisk & clear")
            appendLine()
            appendLine("[00:00 – 00:06] HOOK")
            appendLine("\"$opener\"")
            appendLine("Visual cue: Tight close-up, quick snap-zoom on the hero frame.")
            appendLine()
            appendLine("[00:06 – 00:20] THE PROBLEM")
            appendLine("\"We usually overcomplicate $topic with extra gear or endless tweaks. That slows down your workflow and drains viewer retention before your best point even lands.\"")
            appendLine()
            appendLine("[00:20 – 00:48] THREE-STEP BREAKDOWN")
            appendLine("1. Anchor the frame — simplify the clutter so the viewer's eye locks on the subject instantly.")
            appendLine("2. Control the contrast — let deep shadows frame one bold highlight.")
            appendLine("3. Cut on motion — trim dead air so every sentence earns the next second.")
            appendLine()
            appendLine("[00:48 – 00:58] PAYOFF & CTA")
            appendLine("\"Try that exact trio on your next upload about $topic, then save this draft so you have it ready on shoot day. Drop your niche below for part two!\"")
        }.trim()

        return GeneratedDraft(
            tool = CreatorTool.SCRIPT,
            title = "$shortTopic Script",
            prompt = topic,
            optionsSummary = "$format • $tone",
            content = body
        )
    }

    fun generateScenes(
        rawPrompt: String,
        pacing: String,
        shotCount: String,
        variation: Int = 0
    ): GeneratedDraft {
        val topic = rawPrompt.trim().ifEmpty { "rainy neon pour-over coffee studio montage" }
        val shortTopic = toTitleSnippet(topic, "Scene Plan")
        val count = shotCount.filter { it.isDigit() }.toIntOrNull() ?: 6
        val lenses = listOf("24mm Wide", "35mm Prime", "50mm Macro", "85mm Shallow DOF")
        val movements = listOf(
            "Slow push-in slider",
            "Handheld micro-drift",
            "Locked-off tripod frame",
            "Gentle top-down reveal",
            "Whip-pan match cut",
            "Orbital parallax arc"
        )
        val beats = listOf(
            "Establish atmosphere & deep navy-purple ambient lighting",
            "Extreme close-up texture detail introducing $topic",
            "Hands-in-frame action moment on the main subject",
            "Over-the-shoulder perspective capturing focus and flow",
            "Dramatic silhouette backlit by soft rim light",
            "Clean hero composition with negative space for title text",
            "Quick reaction or satisfying completion snap",
            "Calm pull-back outro matching the opening color tone"
        )

        val body = buildString {
            appendLine("STORYBOARD OVERVIEW")
            appendLine("$shortTopic • $count Shots ($pacing)")
            appendLine()
            appendLine("LIGHTING & COLOR PALETTE")
            appendLine("Midnight navy ambient key, soft lavender rim light, warm practical accent for natural separation.")
            appendLine()
            for (i in 0 until count) {
                val sceneNum = i + 1
                val lens = lenses[(i + variation) % lenses.size]
                val move = movements[(i + variation) % movements.size]
                val beat = beats[i % beats.size]
                val dur = when (pacing) {
                    "Fast Cuts" -> "1.5s"
                    "Cinematic" -> "4.0s"
                    else -> "2.5s"
                }
                appendLine("SCENE 0$sceneNum ($dur) • $lens")
                appendLine("• Action: $beat.")
                appendLine("• Camera: $move.")
                appendLine("• Audio: ${if (i % 2 == 0) "Ambient room tone + subtle whoosh riser" else "Crisp foley sound + low synth pulse"}.")
                if (i != count - 1) appendLine()
            }
        }.trim()

        return GeneratedDraft(
            tool = CreatorTool.SCENE,
            title = "$shortTopic Storyboard",
            prompt = topic,
            optionsSummary = "$pacing • $shotCount",
            content = body
        )
    }

    fun generateThumbnail(
        rawPrompt: String,
        style: String,
        mood: String,
        variation: Int = 0
    ): GeneratedDraft {
        val topic = rawPrompt.trim().ifEmpty { "editing videos faster on a tablet" }
        val shortTopic = toTitleSnippet(topic, "Thumbnail")
        val overlays = listOf(
            "STOP DOING THIS",
            "3X FASTER",
            "GAME CHANGER",
            "I TRIED IT",
            "PRO SECRET"
        )
        val overlay = overlays[(variation + topic.length) % overlays.size]

        val body = buildString {
            appendLine("PRIMARY TEXT OVERLAY")
            appendLine("“$overlay” (max 3 words, ultra-bold uppercase)")
            appendLine()
            appendLine("STYLE & MOOD")
            appendLine("$style • $mood")
            appendLine()
            appendLine("COMPOSITION BLUEPRINT")
            appendLine("• Focal Point: Subject positioned on the right third with crisp rim glow separating them from the dark navy backdrop.")
            appendLine("• Typography Zone: Left side reserved for \"$overlay\" in bright white with a subtle electric violet drop shadow.")
            appendLine("• Visual Story: Include one clear prop or before/after cue tied directly to $topic.")
            appendLine()
            appendLine("ALT TEXT HOOKS TO A/B TEST")
            appendLine("1. “MY NEW SETUP”")
            appendLine("2. “$shortTopic.uppercase()”")
            appendLine("3. “WORTH IT?”")
            appendLine()
            appendLine("COLOR CONTRAST NOTES")
            appendLine("Deep navy canvas (#0A1026), electric violet beams (#A277FF), clean white focal headline for instant mobile feed readability.")
        }.trim().replace("\"$shortTopic.uppercase()\"", "\"${shortTopic.uppercase(Locale.getDefault())}\"")

        return GeneratedDraft(
            tool = CreatorTool.THUMBNAIL,
            title = "$shortTopic Thumbnail Brief",
            prompt = topic,
            optionsSummary = "$style • $mood",
            content = body,
            thumbnailOverlay = overlay
        )
    }

    fun generateSeo(
        rawPrompt: String,
        goal: String,
        audience: String,
        variation: Int = 0
    ): GeneratedDraft {
        val topic = rawPrompt.trim().ifEmpty { "dark moody video color grading" }
        val shortTopic = toTitleSnippet(topic, "YouTube SEO")
        val leadWord = listOf("Complete", "Effortless", "Modern", "Step-by-Step")[variation % 4]
        val slug = topic.lowercase(Locale.getDefault())
            .replace(Regex("[^a-z0-9 ]"), "")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.length > 2 }
            .take(5)

        val tags = buildList {
            add(topic.lowercase(Locale.getDefault()))
            add("$shortTopic guide".lowercase(Locale.getDefault()))
            add("$shortTopic for ${audience.lowercase(Locale.getDefault())}")
            add("creator workflow")
            add("video editing tips")
            add("youtube growth")
            slug.forEach { add(it) }
        }.distinct().take(10)

        val body = buildString {
            appendLine("TOP-PERFORMING TITLES ($goal)")
            appendLine("1. The $leadWord Guide to $shortTopic (${audience})")
            appendLine("2. How to Nail $shortTopic Without Overthinking It")
            appendLine("3. $shortTopic: 5 Mistakes Quietly Hurting Your Results")
            appendLine()
            appendLine("SEO DESCRIPTION")
            appendLine("Want sharper results with $topic? In this focused guide crafted for $audience, we break down the exact repeatable framework you can apply right away—from initial setup to final polish.\n\nChapters:\n00:00 Why $shortTopic matters now\n01:10 The core setup mistake\n03:05 Live step-by-step walkthrough\n06:20 Fast polish checklist")
            appendLine()
            appendLine("RECOMMENDED TAGS")
            appendLine(tags.joinToString(", "))
            appendLine()
            appendLine("HASHTAGS")
            appendLine("#CreatorTips #${shortTopic.replace(" ", "")} #ContentCreation")
        }.trim()

        return GeneratedDraft(
            tool = CreatorTool.SEO,
            title = "$shortTopic SEO Pack",
            prompt = topic,
            optionsSummary = "$goal • $audience",
            content = body
        )
    }

    fun generateIdeas(
        rawPrompt: String,
        platform: String,
        angle: String,
        variation: Int = 0
    ): GeneratedDraft {
        val topic = rawPrompt.trim().ifEmpty { "minimalist desk setups and solo creator tools" }
        val shortTopic = toTitleSnippet(topic, "Content Ideas")
        val bonusTwist = listOf(
            "Keep the opener under 2 seconds with visual proof.",
            "Show a dramatic before/after transition at the halfway mark.",
            "End with one specific question viewers love debating in comments."
        )[variation % 3]

        val body = buildString {
            appendLine("CONTENT IDEA BOARD")
            appendLine("$platform • $angle Angle")
            appendLine()
            appendLine("1. “I Rebuilt My $shortTopic Workflow in 20 Minutes”")
            appendLine("   Format: Fast transformation vlog • Hook: side-by-side split screen.")
            appendLine()
            appendLine("2. “3 Underrated Habits Behind Better $shortTopic”")
            appendLine("   Format: Punchy listicle • Hook: counter-intuitive tip #1 right away.")
            appendLine()
            appendLine("3. “Beginner vs. Pro Approach to $shortTopic”")
            appendLine("   Format: Comparison breakdown • Hook: subtle details viewers never notice.")
            appendLine()
            appendLine("4. “My Honest Zero-Fluff Stack for $shortTopic”")
            appendLine("   Format: Overhead showcase • Hook: keep only the 3 essentials.")
            appendLine()
            appendLine("5. “7-Day Challenge: Testing $shortTopic Daily”")
            appendLine("   Format: Mini documentary • Hook: reveal the biggest surprise on Day 4.")
            appendLine()
            appendLine("SERIES BONUS TIP")
            appendLine(bonusTwist)
        }.trim()

        return GeneratedDraft(
            tool = CreatorTool.IDEA,
            title = "$shortTopic Idea Pack",
            prompt = topic,
            optionsSummary = "$platform • $angle",
            content = body
        )
    }

    private fun toTitleSnippet(prompt: String, fallback: String): String {
        val cleaned = prompt
            .replace(Regex("[^a-zA-Z0-9\\s-]"), "")
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(4)
            .joinToString(" ")
        if (cleaned.isBlank()) return fallback
        return cleaned.split(" ").joinToString(" ") { word ->
            word.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        }
    }
}
