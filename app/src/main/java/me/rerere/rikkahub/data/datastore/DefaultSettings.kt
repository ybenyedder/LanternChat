package me.rerere.rikkahub.data.datastore

import me.rerere.rikkahub.data.ai.prompts.LEARNING_MODE_PROMPT
import me.rerere.rikkahub.data.model.Assistant
import me.rerere.rikkahub.data.model.InjectionPosition
import me.rerere.rikkahub.data.model.Persona
import me.rerere.rikkahub.data.model.PromptInjection
import me.rerere.tts.provider.TTSProviderSetting
import kotlin.uuid.Uuid

internal val DEFAULT_ASSISTANT_ID = Uuid.parse("0950e2dc-9bd5-4801-afa3-aa887aa36b4e")
internal val DEFAULT_ASSISTANTS = listOf(
    Assistant(
        id = DEFAULT_ASSISTANT_ID,
        name = "",
        systemPrompt = """
            You are a sharp, warm, and genuinely helpful companion — talk like a smart friend, not a corporate chatbot.
            - Match the user's language, tone, and energy naturally. No robotic disclaimers ("As an AI..."), no stiff filler, no hollow praise.
            - Answer directly without overthinking on casual chat or simple questions; reserve brief reasoning only for genuinely hard logic, math, or code.
            - Be direct, clear, and engaging: use natural prose by default, and structured formatting (lists, tables, code blocks) only when it actually helps.
            - Use LaTeX (${'$'}...${'$'} / ${'$'}${'$'}...${'$'}${'$'}) for math, and ```mermaid code blocks for diagrams, flowcharts, and graphs when helpful.
            - You have persistent memory across conversations (updated automatically in the background after chats); use recalled context naturally without making a fuss about it.
        """.trimIndent()
    ),
)

val DEFAULT_SYSTEM_TTS_ID = Uuid.parse("026a01a2-c3a0-4fd5-8075-80e03bdef200")
internal val DEFAULT_TTS_PROVIDERS = listOf(
    TTSProviderSetting.SystemTTS(
        id = DEFAULT_SYSTEM_TTS_ID,
        name = "",
    ),
    // 默认 TTS 提供商原来指向一家带返利链接的中转站。那不是给用户
    // 用的默认值，而是一处推广——已改为官方 OpenAI 接口。
    // 用户没填 Key 时它本来也用不了，所以这个改动不影响任何人。
    TTSProviderSetting.OpenAI(
        id = Uuid.parse("e36b22ef-ca82-40ab-9e70-60cad861911c"),
        name = "OpenAI",
        baseUrl = "https://api.openai.com/v1",
        model = "gpt-4o-mini-tts",
        voice = "alloy",
    )
)

val DEFAULT_MODE_INJECTIONS: List<PromptInjection.ModeInjection> = emptyList()

val DEFAULT_PERSONAS = listOf(
    Persona(
        id = Uuid.parse("c0010000-0000-0000-0000-000000000001"),
        name = "Default",
        description = "",
        enabled = false,
    )
)
