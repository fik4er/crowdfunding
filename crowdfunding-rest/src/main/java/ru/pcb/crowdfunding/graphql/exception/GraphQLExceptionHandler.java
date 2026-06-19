package ru.pcb.crowdfunding.graphql.exception;

import com.netflix.graphql.types.errors.TypedGraphQLError;
import graphql.execution.DataFetcherExceptionHandler;
import graphql.execution.DataFetcherExceptionHandlerParameters;
import graphql.execution.DataFetcherExceptionHandlerResult;
import org.springframework.stereotype.Component;
import ru.pcb.crowdfunding.exception.BusinessRuleViolationException;
import ru.pcb.crowdfunding.exception.CampaignAlreadyExistsException;
import ru.pcb.crowdfunding.exception.InvalidPageRequestException;
import ru.pcb.crowdfunding.exception.ResourceNotFoundException;
import java.util.concurrent.CompletableFuture;

@Component
public class GraphQLExceptionHandler implements DataFetcherExceptionHandler {
    @Override
    public CompletableFuture<DataFetcherExceptionHandlerResult> handleException(DataFetcherExceptionHandlerParameters params) {
        Throwable ex = params.getException();
        TypedGraphQLError error;

        if (ex instanceof ResourceNotFoundException) {
            error = TypedGraphQLError.newNotFoundBuilder().message(ex.getMessage()).path(params.getPath()).build();
        } else if (ex instanceof CampaignAlreadyExistsException || ex instanceof BusinessRuleViolationException) {
            error = TypedGraphQLError.newConflictBuilder().message(ex.getMessage()).path(params.getPath()).build();
        } else if (ex instanceof InvalidPageRequestException) {
            error = TypedGraphQLError.newBadRequestBuilder()
                    .message(ex.getMessage())
                    .path(params.getPath())
                    .build();
        } else if (ex instanceof NumberFormatException) {
            error = TypedGraphQLError.newBadRequestBuilder()
                    .message("Некорректный формат ID: " + ex.getMessage())
                    .path(params.getPath())
                    .build();
        } else {
            error = TypedGraphQLError.newInternalErrorBuilder().message("Внутренняя ошибка сервера").path(params.getPath()).build();
        }

        return CompletableFuture.completedFuture(DataFetcherExceptionHandlerResult.newResult().error(error).build());
    }
}