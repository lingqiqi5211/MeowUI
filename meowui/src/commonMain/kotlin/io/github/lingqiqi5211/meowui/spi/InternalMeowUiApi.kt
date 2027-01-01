package io.github.lingqiqi5211.meowui.spi

@RequiresOptIn(
    message = "Internal MeowUI cross-module SPI for theme suites and optional capability extensions.",
    level = RequiresOptIn.Level.WARNING,
)
@Retention(AnnotationRetention.BINARY)
annotation class InternalMeowUiApi
