package com.example.ui.markdown

import com.example.ai.ArtifactItem

sealed interface MarkdownBlock {
    data class Thinking(val text: String, val isStreaming: Boolean) : MarkdownBlock
    data class CodeBlock(val language: String, val code: String, val isStreaming: Boolean = false) : MarkdownBlock
    data class Heading(val level: Int, val text: String) : MarkdownBlock
    data class BulletItem(val text: String, val indent: Int = 0) : MarkdownBlock
    data class NumberedItem(val number: String, val text: String) : MarkdownBlock
    data class Quote(val text: String) : MarkdownBlock
    data object Divider : MarkdownBlock
    data class Paragraph(val text: String) : MarkdownBlock
}

object MarkdownParser {
    private val THINKING_COMPLETE_REGEX = Regex("<thinking>([\\s\\S]*?)</thinking>", RegexOption.IGNORE_CASE)
    private val CODE_FENCE_REGEX = Regex("```([a-zA-Z0-9_+#.-]*)\\s*\\n([\\s\\S]*?)```")
    private val NUMBERED_REGEX = Regex("^(\\d+)\\.\\s+(.*)$")
    private val HEADING_REGEX = Regex("^(#{1,4})\\s+(.*)$")

    fun parse(rawInput: String, isCurrentlyStreaming: Boolean = false): List<MarkdownBlock> {
        if (rawInput.isBlank()) return emptyList()
        val blocks = mutableListOf<MarkdownBlock>()

        // 1. Extract <thinking> block if present (complete or still streaming)
        var remaining = rawInput
        val completeThinkMatch = THINKING_COMPLETE_REGEX.find(remaining)
        if (completeThinkMatch != null) {
            val thought = completeThinkMatch.groupValues[1].trim()
            if (thought.isNotEmpty()) {
                blocks.add(MarkdownBlock.Thinking(thought, isStreaming = false))
            }
            remaining = remaining.removeRange(completeThinkMatch.range).trimStart()
        } else {
            val openIdx = remaining.indexOf("<thinking>", ignoreCase = true)
            if (openIdx >= 0) {
                val afterOpen = remaining.substring(openIdx + "<thinking>".length).trim()
                blocks.add(MarkdownBlock.Thinking(afterOpen, isStreaming = isCurrentlyStreaming))
                remaining = remaining.substring(0, openIdx).trim()
            }
        }

        // 2. Parse fenced code blocks and prose sequentially
        val lines = remaining.split('\n')
        val paragraphBuffer = mutableListOf<String>()
        var inCodeBlock = false
        var codeLang = ""
        val codeBuffer = mutableListOf<String>()

        fun flushParagraph() {
            if (paragraphBuffer.isNotEmpty()) {
                val joined = paragraphBuffer.joinToString("\n").trim()
                if (joined.isNotEmpty()) {
                    blocks.add(MarkdownBlock.Paragraph(joined))
                }
                paragraphBuffer.clear()
            }
        }

        for (line in lines) {
            val trimmed = line.trim()
            if (inCodeBlock) {
                if (trimmed.startsWith("```")) {
                    blocks.add(
                        MarkdownBlock.CodeBlock(
                            language = codeLang.ifBlank { "text" },
                            code = codeBuffer.joinToString("\n"),
                            isStreaming = false
                        )
                    )
                    codeBuffer.clear()
                    codeLang = ""
                    inCodeBlock = false
                } else {
                    codeBuffer.add(line)
                }
                continue
            }

            if (trimmed.startsWith("```")) {
                flushParagraph()
                codeLang = trimmed.removePrefix("```").trim()
                inCodeBlock = true
                continue
            }

            if (trimmed.isEmpty()) {
                flushParagraph()
                continue
            }

            if (trimmed == "---" || trimmed == "***" || trimmed == "___") {
                flushParagraph()
                blocks.add(MarkdownBlock.Divider)
                continue
            }

            val headingMatch = HEADING_REGEX.find(trimmed)
            if (headingMatch != null) {
                flushParagraph()
                blocks.add(
                    MarkdownBlock.Heading(
                        level = headingMatch.groupValues[1].length,
                        text = headingMatch.groupValues[2].trim()
                    )
                )
                continue
            }

            if (trimmed.startsWith("> ")) {
                flushParagraph()
                blocks.add(MarkdownBlock.Quote(trimmed.removePrefix("> ").trim()))
                continue
            }

            if (trimmed.startsWith("- ") || trimmed.startsWith("* ") || trimmed.startsWith("• ")) {
                flushParagraph()
                val leadingSpaces = line.indexOfFirst { !it.isWhitespace() }.coerceAtLeast(0)
                blocks.add(
                    MarkdownBlock.BulletItem(
                        text = trimmed.drop(2).trim(),
                        indent = (leadingSpaces / 2).coerceAtMost(2)
                    )
                )
                continue
            }

            val numMatch = NUMBERED_REGEX.find(trimmed)
            if (numMatch != null) {
                flushParagraph()
                blocks.add(
                    MarkdownBlock.NumberedItem(
                        number = numMatch.groupValues[1],
                        text = numMatch.groupValues[2].trim()
                    )
                )
                continue
            }

            paragraphBuffer.add(line)
        }

        if (inCodeBlock) {
            blocks.add(
                MarkdownBlock.CodeBlock(
                    language = codeLang.ifBlank { "text" },
                    code = codeBuffer.joinToString("\n"),
                    isStreaming = isCurrentlyStreaming
                )
            )
        } else {
            flushParagraph()
        }

        return blocks
    }

    fun extractArtifacts(
        messageId: String,
        content: String,
        conversationId: String,
        conversationTitle: String,
        createdAt: Long
    ): List<ArtifactItem> {
        return CODE_FENCE_REGEX.findAll(content).mapIndexedNotNull { index, match ->
            val lang = match.groupValues[1].trim().ifBlank { "text" }
            val code = match.groupValues[2].trimEnd()
            val lineCount = code.count { it == '\n' } + 1
            if (lineCount < 3 && code.length < 80) return@mapIndexedNotNull null
            ArtifactItem(
                id = "${messageId}_$index",
                title = inferArtifactTitle(lang, code, conversationTitle),
                language = lang,
                code = code,
                conversationId = conversationId,
                conversationTitle = conversationTitle,
                createdAt = createdAt
            )
        }.toList()
    }

    private fun inferArtifactTitle(lang: String, code: String, fallback: String): String {
        val firstDecl = Regex("(?:class|fun|function|def|interface|object|data class|struct)\\s+([A-Za-z0-9_]+)")
            .find(code)?.groupValues?.get(1)
        if (!firstDecl.isNullOrBlank()) return "$firstDecl.${langExtension(lang)}"
        val titleTag = Regex("<title>(.*?)</title>", RegexOption.IGNORE_CASE).find(code)?.groupValues?.get(1)
        if (!titleTag.isNullOrBlank()) return titleTag.take(28)
        val cleanFallback = fallback.take(24).trim()
        return if (cleanFallback.isNotEmpty()) "$cleanFallback (${lang.uppercase()})" else "Artefakt.${langExtension(lang)}"
    }

    private fun langExtension(lang: String): String = when (lang.lowercase()) {
        "kotlin", "kt" -> "kt"
        "python", "py" -> "py"
        "javascript", "js" -> "js"
        "typescript", "ts" -> "ts"
        "html" -> "html"
        "css" -> "css"
        "json" -> "json"
        "sql" -> "sql"
        "java" -> "java"
        "xml" -> "xml"
        "bash", "sh", "shell" -> "sh"
        "swift" -> "swift"
        "dart" -> "dart"
        "cpp", "c++" -> "cpp"
        else -> "txt"
    }
}
