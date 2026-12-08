package edu.erp.organisation.config;
import com.fasterxml.jackson.core.StreamReadConstraints;
import com.fasterxml.jackson.databind.cfg.CoercionAction;
import com.fasterxml.jackson.databind.cfg.CoercionInputShape;
import com.fasterxml.jackson.databind.type.LogicalType;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.*;
@Configuration
public class JsonConfig {
    @Bean Jackson2ObjectMapperBuilderCustomizer strictJson(){
        return builder->builder.postConfigurer(mapper->{
            mapper.getFactory().setStreamReadConstraints(StreamReadConstraints.builder().maxStringLength(4096).maxDocumentLength(16384).maxNestingDepth(20).maxNumberLength(30).build());
            var textual=mapper.coercionConfigFor(LogicalType.Textual);
            for(var shape:new CoercionInputShape[]{CoercionInputShape.Integer,CoercionInputShape.Float,CoercionInputShape.Boolean})textual.setCoercion(shape,CoercionAction.Fail);
            mapper.coercionConfigFor(LogicalType.Integer).setCoercion(CoercionInputShape.String,CoercionAction.Fail);
        });
    }
}
