package com.example.snowpark.udf;

import com.snowflake.snowpark_java.types.DataTypes;
import com.snowflake.snowpark_java.udf.JavaUDF0;

public class SampleUDF implements JavaUDF0<String> {
    
    /*public SampleUDF() {
        super(
            DataTypes.StringType,
            DataTypes.StringType,
            SampleUDF::call
        );
    }*/
    
   /* private static String execute() {
        return "success";
    }*/

    @Override
    public String call() {
        return "success";
    }
}
