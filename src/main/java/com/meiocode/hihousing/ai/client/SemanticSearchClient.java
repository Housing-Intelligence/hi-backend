package com.meiocode.hihousing.ai.client;

import com.meiocode.hihousing.ai.dto.SemanticSearchRequest;
import com.meiocode.hihousing.ai.dto.SemanticSearchResponse;

public interface SemanticSearchClient {

    SemanticSearchResponse search(SemanticSearchRequest request);
}
