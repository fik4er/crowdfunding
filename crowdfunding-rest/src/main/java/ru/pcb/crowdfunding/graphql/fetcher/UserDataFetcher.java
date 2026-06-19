package ru.pcb.crowdfunding.graphql.fetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import ru.pcb.crowdfunding.dto.PagedResponse;
import ru.pcb.crowdfunding.dto.PatchUserRequest;
import ru.pcb.crowdfunding.dto.UserRequest;
import ru.pcb.crowdfunding.dto.UserResponse;
import ru.pcb.crowdfunding.graphql.types.CreateUserInputGql;
import ru.pcb.crowdfunding.graphql.types.PageInfoGql;
import ru.pcb.crowdfunding.graphql.types.UpdateUserInputGql;
import ru.pcb.crowdfunding.graphql.types.UserConnectionGql;
import ru.pcb.crowdfunding.service.PaginationValidator;
import ru.pcb.crowdfunding.service.UserService;

@DgsComponent
public class UserDataFetcher {
    private final UserService userService;

    public UserDataFetcher(UserService userService) {
        this.userService = userService;
    }

    @DgsQuery
    public UserResponse user(@InputArgument String id) {
        return userService.findById(Long.parseLong(id));
    }

    @DgsQuery
    public UserConnectionGql users(@InputArgument Integer page, @InputArgument Integer size) {
        int requestedPage = page != null ? page : 0;
        int requestedSize = size != null ? size : PaginationValidator.DEFAULT_PAGE_SIZE;
        PaginationValidator.ValidatedPageRequest pageRequest = PaginationValidator.validate(requestedPage, requestedSize);

        PagedResponse<UserResponse> paged = userService.findAll(
                pageRequest.page(),
                pageRequest.size()
        );

        return new UserConnectionGql(
                paged.content(),
                new PageInfoGql(
                        paged.pageNumber(),
                        paged.pageSize(),
                        paged.totalPages(),
                        paged.last()
                ),
                (int) paged.totalElements()
        );
    }

    @DgsMutation
    public UserResponse createUser(@InputArgument CreateUserInputGql input) {
        return userService.create(new UserRequest(
                input.firstName(),
                input.lastName(),
                input.email(),
                input.shippingAddress()
        ));
    }

    @DgsMutation
    public UserResponse updateUser(@InputArgument String id, @InputArgument UpdateUserInputGql input) {
        return userService.patchUser(Long.parseLong(id), new PatchUserRequest(
                input.firstName(),
                input.lastName(),
                input.email(),
                input.shippingAddress()
        ));
    }

    @DgsMutation
    public boolean deleteUser(@InputArgument String id) {
        userService.delete(Long.parseLong(id));
        return true;
    }
}