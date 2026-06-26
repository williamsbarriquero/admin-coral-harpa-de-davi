package br.com.evoluwill.chd.admin.infrastructure.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import br.com.evoluwill.chd.admin.application.usecases.member.create.CreateMemberOutput;
import br.com.evoluwill.chd.admin.application.usecases.member.update.UpdateMemberOutput;
import br.com.evoluwill.chd.admin.domain.pagination.Pagination;
import br.com.evoluwill.chd.admin.infrastructure.member.models.CreateMemberRequest;
import br.com.evoluwill.chd.admin.infrastructure.member.models.MemberResponse;
import br.com.evoluwill.chd.admin.infrastructure.member.models.UpdateMemberRequest;

@RequestMapping(value = "members")
@Tag(name = "Member")
public interface MemberAPI {

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Create a new member")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Created successfully"),
            @ApiResponse(responseCode = "422", description = "A validation error was thrown"),
            @ApiResponse(responseCode = "500", description = "An internal server error was thrown"), })
    ResponseEntity<CreateMemberOutput> create(@RequestBody CreateMemberRequest input);

    @GetMapping
    @Operation(summary = "List all members paginated")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listed successfully"),
            @ApiResponse(responseCode = "422", description = "A invalid parameter was received"),
            @ApiResponse(responseCode = "500", description = "An internal server error was thrown"), })
    Pagination<MemberResponse> list(
            @RequestParam(name = "search", required = false, defaultValue = "") final String search,
            @RequestParam(name = "page", required = false, defaultValue = "0") final int page,
            @RequestParam(name = "perPage", required = false, defaultValue = "10") final int perPage,
            @RequestParam(name = "sort", required = false, defaultValue = "name") final String sort,
            @RequestParam(name = "dir", required = false, defaultValue = "asc") final String direction);

    @GetMapping(value = "{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get a member by it's identifier")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Member retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Member was not found"),
            @ApiResponse(responseCode = "500", description = "An internal server error was thrown"), })
    MemberResponse getById(@PathVariable(name = "id") String id);

    @PutMapping(value = "{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Update a member by it's identifier")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Member updated successfully"),
            @ApiResponse(responseCode = "404", description = "Member was not found"),
            @ApiResponse(responseCode = "500", description = "An internal server error was thrown"), })
    ResponseEntity<UpdateMemberOutput> updateById(
            @PathVariable(name = "id") String id,
            @RequestBody UpdateMemberRequest input);

    @DeleteMapping(value = "{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a member by it's identifier")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Member deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Member was not found"),
            @ApiResponse(responseCode = "500", description = "An internal server error was thrown"), })
    void deleteById(@PathVariable(name = "id") String id);
}
