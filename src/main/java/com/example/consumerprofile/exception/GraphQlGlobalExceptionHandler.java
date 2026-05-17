package com.example.consumerprofile.exception;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

@Component
public class GraphQlGlobalExceptionHandler extends DataFetcherExceptionResolverAdapter {

    @Override
    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment environment) {
        if (ex instanceof ResourceNotFoundException) {
            return build(environment, ex, ErrorType.NOT_FOUND);
        }
        if (ex instanceof InvalidJsonPayloadException || ex instanceof InvalidJsonPathException || ex instanceof IllegalArgumentException) {
            return build(environment, ex, ErrorType.BAD_REQUEST);
        }
        return build(environment, ex, ErrorType.INTERNAL_ERROR);
    }

    private GraphQLError build(DataFetchingEnvironment environment, Throwable exception, ErrorType errorType) {
        return GraphqlErrorBuilder.newError(environment)
                .errorType(errorType)
                .message(exception.getMessage())
                .build();
    }
}
