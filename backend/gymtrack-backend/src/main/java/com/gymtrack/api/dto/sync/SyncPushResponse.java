package com.gymtrack.api.dto.sync;

import java.util.List;

public record SyncPushResponse(
        List<SyncItemResult> results
) {}
