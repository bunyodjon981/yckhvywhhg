package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.ArtifactItem
import com.example.ui.markdown.MarkdownBlock
import com.example.ui.markdown.MarkdownParser
import com.example.ui.theme.ClaudeCodeBg
import com.example.ui.theme.ClaudeCodeComment
import com.example.ui.theme.ClaudeCodeHeader
import com.example.ui.theme.ClaudeCodeKeyword
import com.example.ui.theme.ClaudeCodeMuted
import com.example.ui.theme.ClaudeCodeNumber
import com.example.ui.theme.ClaudeCodeString
import com.example.ui.theme.ClaudeCodeStyle
import com.example.ui.theme.ClaudeCodeText
import com.example.ui.theme.ClaudeCodeType
import com.example.ui.theme.ClaudeProseStyle
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.KlaudThemeTokens
import com.example.ui.theme.NewsreaderFontFamily
import kotlinx.coroutines.delay

@Composable
fun ClaudeMarkdownContent(
    content: String,
    isStreaming: Boolean,
    conversationId: String,
    conversationTitle: String,
    onOpenArtifact: (ArtifactItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val blocks = remember(content, isStreaming) {
        MarkdownParser.parse(content, isCurrentlyStreaming = isStreaming)
    }

    SelectionContainer {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            blocks.forEachIndexed { index, block ->
                val isLast = index == blocks.lastIndex
                when (block) {
                    is MarkdownBlock.Thinking -> {
                        ThinkingAccordion(
                            text = block.text,
                            isStreaming = block.isStreaming
                        )
                    }

                    is MarkdownBlock.CodeBlock -> {
                        ClaudeCodeBlockCard(
                            language = block.language,
                            code = block.code,
                            isStreaming = block.isStreaming,
                            onOpenArtifact = {
                                val title = "${block.language.uppercase()} artefakt"
                                onOpenArtifact(
                                    ArtifactItem(
                                        id = "${conversationId}_${index}_${block.code.hashCode()}",
                                        title = title,
                                        language = block.language,
                                        code = block.code,
                                        conversationId = conversationId,
                                        conversationTitle = conversationTitle
                                    )
                                )
                            }
                        )
                    }

                    is MarkdownBlock.Heading -> {
                        val sizeSp = when (block.level) {
                            1 -> 22.sp
                            2 -> 19.5.sp
                            3 -> 17.5.sp
                            else -> 16.5.sp
                        }
                        Text(
                            text = formatInlineMarkdown(block.text),
                            style = ClaudeProseStyle.copy(
                                fontFamily = NewsreaderFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = sizeSp,
                                lineHeight = sizeSp * 1.3f
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = if (index == 0) 0.dp else 4.dp)
                        )
                    }

                    is MarkdownBlock.BulletItem -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = (block.indent * 16 + 4).dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 10.dp)
                                    .size(5.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                        CircleShape
                                    )
                            )
                            Text(
                                text = formatInlineMarkdown(block.text),
                                style = ClaudeProseStyle,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    is MarkdownBlock.NumberedItem -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${block.number}.",
                                style = ClaudeProseStyle.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = formatInlineMarkdown(block.text),
                                style = ClaudeProseStyle,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    is MarkdownBlock.Quote -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp)
                                )
                                .padding(vertical = 8.dp, horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(22.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primary,
                                        RoundedCornerShape(2.dp)
                                    )
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = formatInlineMarkdown(block.text),
                                style = ClaudeProseStyle.copy(fontStyle = FontStyle.Italic),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    MarkdownBlock.Divider -> {
                        HorizontalDivider(
                            color = KlaudThemeTokens.colors.borderSubtle,
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    is MarkdownBlock.Paragraph -> {
                        Text(
                            text = formatInlineMarkdown(block.text),
                            style = ClaudeProseStyle,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                if (isLast && isStreaming && block !is MarkdownBlock.Thinking) {
                    ClaudeStreamingDot()
                }
            }
        }
    }
}

@Composable
private fun ThinkingAccordion(
    text: String,
    isStreaming: Boolean
) {
    var expanded by remember(isStreaming) { mutableStateOf(isStreaming) }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "thinking_chevron"
    )
    val ext = KlaudThemeTokens.colors

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
        border = androidx.compose.foundation.BorderStroke(1.dp, ext.borderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isStreaming) {
                    ClaudeSparkLogo(size = 16.dp, isAnimating = true)
                } else {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = if (isStreaming) "Fikrlamoqda…" else "Fikrlash jarayoni",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "Yig'ish" else "Ochish",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(chevronRotation)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 12.dp)
                ) {
                    HorizontalDivider(
                        color = ext.borderSubtle,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                    Text(
                        text = text.ifBlank { "Bosqichma-bosqich tahlil qilinmoqda…" },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontStyle = FontStyle.Italic,
                            lineHeight = 20.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ClaudeCodeBlockCard(
    language: String,
    code: String,
    isStreaming: Boolean = false,
    onOpenArtifact: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    val highlighted = remember(code, language) { highlightCode(code, language) }
    val showArtifactButton = onOpenArtifact != null && !isStreaming &&
        (code.count { it == '\n' } >= 2 || code.length >= 80)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ClaudeCodeBg)
            .border(1.dp, Color(0xFF35332F), RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ClaudeCodeHeader)
                .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = language.lowercase().ifBlank { "code" },
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily
                ),
                color = ClaudeCodeMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (showArtifactButton) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenArtifact.invoke() }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Code,
                        contentDescription = "Artefakt sifatida ochish",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Artefakt",
                        style = MaterialTheme.typography.labelSmall,
                        color = ClaudeCodeText
                    )
                }
            }

            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        clipboard.setText(AnnotatedString(code))
                        copied = true
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                    contentDescription = if (copied) "Nusxalandi" else "Kodni nusxalash",
                    tint = if (copied) ClaudeCodeString else ClaudeCodeMuted,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = if (copied) "Nusxalandi" else "Nusxalash",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (copied) ClaudeCodeString else ClaudeCodeMuted
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = highlighted,
                style = ClaudeCodeStyle,
                color = ClaudeCodeText
            )
        }
    }
}

@Composable
private fun formatInlineMarkdown(text: String): AnnotatedString {
    val inlineBg = MaterialTheme.colorScheme.surfaceVariant
    val primaryColor = MaterialTheme.colorScheme.primary
    return remember(text, inlineBg, primaryColor) {
        buildAnnotatedString {
            var i = 0
            while (i < text.length) {
                when {
                    // Inline code: `code`
                    text[i] == '`' -> {
                        val end = text.indexOf('`', i + 1)
                        if (end > i) {
                            val codeContent = text.substring(i + 1, end)
                            val startIdx = length
                            append(codeContent)
                            addStyle(
                                SpanStyle(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 13.5.sp,
                                    background = inlineBg,
                                    color = primaryColor
                                ),
                                start = startIdx,
                                end = length
                            )
                            i = end + 1
                        } else {
                            append(text[i])
                            i++
                        }
                    }

                    // Bold: **text**
                    text.startsWith("**", i) -> {
                        val end = text.indexOf("**", i + 2)
                        if (end > i + 1) {
                            val boldContent = text.substring(i + 2, end)
                            val startIdx = length
                            append(boldContent)
                            addStyle(
                                SpanStyle(fontWeight = FontWeight.Bold),
                                start = startIdx,
                                end = length
                            )
                            i = end + 2
                        } else {
                            append(text[i])
                            i++
                        }
                    }

                    // Italic: *text*
                    text[i] == '*' && (i + 1 < text.length && text[i + 1] != ' ') -> {
                        val end = text.indexOf('*', i + 1)
                        if (end > i + 1) {
                            val italicContent = text.substring(i + 1, end)
                            val startIdx = length
                            append(italicContent)
                            addStyle(
                                SpanStyle(fontStyle = FontStyle.Italic),
                                start = startIdx,
                                end = length
                            )
                            i = end + 1
                        } else {
                            append(text[i])
                            i++
                        }
                    }

                    else -> {
                        append(text[i])
                        i++
                    }
                }
            }
        }
    }
}

private val CODE_KEYWORDS = setOf(
    "fun", "val", "var", "class", "object", "interface", "data", "sealed", "enum",
    "return", "if", "else", "when", "for", "while", "import", "package", "private",
    "public", "internal", "override", "suspend", "true", "false", "null", "try",
    "catch", "throw", "def", "from", "as", "async", "await", "function", "const",
    "let", "export", "default", "new", "this", "SELECT", "FROM", "WHERE", "INSERT",
    "UPDATE", "DELETE", "CREATE", "TABLE", "in", "is", "by", "lambda", "with"
)

fun highlightCode(code: String, language: String): AnnotatedString = buildAnnotatedString {
    append(code)
    // Comments (// ... or # ...)
    val commentPattern = if (language.lowercase() in listOf("python", "py", "bash", "sh", "yaml")) {
        Regex("#[^\\n]*")
    } else {
        Regex("//[^\\n]*")
    }
    commentPattern.findAll(code).forEach { match ->
        addStyle(
            SpanStyle(color = ClaudeCodeComment, fontStyle = FontStyle.Italic),
            match.range.first,
            match.range.last + 1
        )
    }

    // Strings
    Regex("\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'").findAll(code).forEach { match ->
        addStyle(SpanStyle(color = ClaudeCodeString), match.range.first, match.range.last + 1)
    }

    // Numbers
    Regex("\\b\\d+(?:\\.\\d+)?\\b").findAll(code).forEach { match ->
        addStyle(SpanStyle(color = ClaudeCodeNumber), match.range.first, match.range.last + 1)
    }

    // Keywords
    Regex("\\b[A-Za-z_][A-Za-z0-9_]*\\b").findAll(code).forEach { match ->
        val word = match.value
        when {
            word in CODE_KEYWORDS -> addStyle(
                SpanStyle(color = ClaudeCodeKeyword, fontWeight = FontWeight.Medium),
                match.range.first,
                match.range.last + 1
            )
            word.first().isUpperCase() && word.length > 1 && word.any { it.isLowerCase() } -> addStyle(
                SpanStyle(color = ClaudeCodeType),
                match.range.first,
                match.range.last + 1
            )
        }
    }
}
