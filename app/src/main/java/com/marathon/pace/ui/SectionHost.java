package com.marathon.pace.ui;

/** Cross-section notifications handled by MainActivity. */
public interface SectionHost {

    void onHistoryChanged();

    void onDataCleared();
}
