package com.meiocode.hihousing.ai.enums;

/**
 * High-level category of a user's request.
 */
public enum RequestMode {

    /**
     * Query structured and deterministic data.
     * Example: Which Beijing area has the lowest average rent?
     */
    DATA_QUERY,

    /**
     * Search and match based on semantic requirements.
     * Example: Find quiet neighborhoods with good green spaces.
     */
    SEMANTIC_SEARCH,

    /**
     * Handle normal conversation, clarification, and guidance.
     */
    CONVERSATION
}
