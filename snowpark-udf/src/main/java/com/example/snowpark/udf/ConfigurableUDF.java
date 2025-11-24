package com.example.snowpark.udf;

import com.example.snowpark.util.PropertyUtil;
//import com.snowflake.snowpark_java.types.SQLDataType;
//import com.snowflake.snowpark_java.types.StructField;
//import com.snowflake.snowpark_java.types.StructType;
import com.snowflake.snowpark_java.udf.JavaUDF1;

/**
 * A sample UDF that demonstrates how to use PropertyUtil to enable/disable features.
 */
public class ConfigurableUDF implements JavaUDF1<String, String> {
    
    private static final String FEATURE_ADVANCED_LOGGING = "feature.advanced.logging.enabled";
    private static final String FEATURE_SPECIAL_PROCESSING = "feature.special.processing.enabled";
    private static final String MAX_RETRY_ATTEMPTS = "max.retry.attempts";
    
    public ConfigurableUDF() {
        /*super(
            ConfigurableUDF::process,
            StructType.create(StructField.create("input", SQLDataType.StringType)),
            SQLDataType.StringType
        );*/
    }
    
    private static String process(String input) {
        try {
            // Example of using feature flags
            if (PropertyUtil.getBooleanProperty(FEATURE_SPECIAL_PROCESSING)) {
                input = applySpecialProcessing(input);
            }
            
            // Example of using configuration values
            int maxAttempts = PropertyUtil.getIntProperty(MAX_RETRY_ATTEMPTS, 3);
            
            // Example of conditional logging
            if (PropertyUtil.getBooleanProperty(FEATURE_ADVANCED_LOGGING)) {
                System.out.println("Processing input: " + input + " with max attempts: " + maxAttempts);
            }
            
            // Your business logic here
            return input.toUpperCase();
            
        } catch (Exception e) {
            if (PropertyUtil.getBooleanProperty(FEATURE_ADVANCED_LOGGING)) {
                e.printStackTrace();
            }
            throw e;
        }
    }
    
    private static String applySpecialProcessing(String input) {
        // Example of special processing that can be toggled via config
        return "PROCESSED_" + input;
    }

    @Override
    public String call(String s) {
        return "";
    }
}
