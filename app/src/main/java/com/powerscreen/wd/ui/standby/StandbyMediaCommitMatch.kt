package com.powerscreen.wd.ui.standby

import com.powerscreen.wd.data.standby.StagedCandidate
import com.powerscreen.wd.data.standby.StandbyActive
import com.powerscreen.wd.data.standby.StandbyFraming

/** Identifies only the requested candidate, generation, kind and committed framing. */
internal fun isExpectedCommit(
    candidate: StagedCandidate,
    framing: StandbyFraming,
    active: StandbyActive,
): Boolean = active.file == candidate.file && active.generation == candidate.generation &&
    active.kind == candidate.kind && active.framing == framing
