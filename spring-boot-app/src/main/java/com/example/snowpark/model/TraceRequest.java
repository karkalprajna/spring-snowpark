package com.example.snowpark.model;

import lombok.Data;
import java.util.List;

@Data
public class TraceRequest {
    private List<String> traceIds;
}
