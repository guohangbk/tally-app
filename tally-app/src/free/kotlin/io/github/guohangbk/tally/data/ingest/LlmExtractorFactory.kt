package io.github.guohangbk.tally.data.ingest

import io.github.guohangbk.tally.data.ai.AiBillDraftService
import io.github.guohangbk.tally.domain.ingest.LlmExtractor
import io.github.guohangbk.tally.domain.parser.QuickNoteCatalog

fun createLlmExtractor(
    service: AiBillDraftService,
    catalog: suspend () -> QuickNoteCatalog,
): LlmExtractor = DefaultLlmExtractor(service, catalog)
