package com.meiocode.hihousing.ai.client;

import com.meiocode.hihousing.ai.dto.DataQueryRequest;
import com.meiocode.hihousing.ai.dto.DataQueryResponse;

public interface DataQueryClient {
    DataQueryResponse query(DataQueryRequest request);
}