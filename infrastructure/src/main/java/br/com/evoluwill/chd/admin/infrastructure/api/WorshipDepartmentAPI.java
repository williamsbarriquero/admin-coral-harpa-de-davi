package br.com.evoluwill.chd.admin.infrastructure.api;

import java.util.List;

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
import org.springframework.web.bind.annotation.ResponseStatus;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.create.CreateWorshipDepartmentOutput;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.update.UpdateWorshipDepartmentOutput;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models.CreateWorshipDepartmentRequest;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models.UpdateWorshipDepartmentRequest;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models.WorshipDepartmentResponse;

@RequestMapping(value = "worship-departments")
@Tag(name = "WorshipDepartment")
public interface WorshipDepartmentAPI {

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Create a new worship department")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Created successfully"),
            @ApiResponse(responseCode = "422", description = "A validation error was thrown"),
            @ApiResponse(responseCode = "500", description = "An internal server error was thrown"), })
    ResponseEntity<CreateWorshipDepartmentOutput> create(@RequestBody CreateWorshipDepartmentRequest input);

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "List all worship departments")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Listed successfully"),
            @ApiResponse(responseCode = "500", description = "An internal server error was thrown"), })
    List<WorshipDepartmentResponse> list();

    @GetMapping(value = "{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get a worship department by it's identifier")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Worship department retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Worship department was not found"),
            @ApiResponse(responseCode = "500", description = "An internal server error was thrown"), })
    WorshipDepartmentResponse getById(@PathVariable(name = "id") String id);

    @PutMapping(value = "{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Update a worship department by it's identifier")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Worship department updated successfully"),
            @ApiResponse(responseCode = "404", description = "Worship department was not found"),
            @ApiResponse(responseCode = "500", description = "An internal server error was thrown"), })
    ResponseEntity<UpdateWorshipDepartmentOutput> updateById(
            @PathVariable(name = "id") String id,
            @RequestBody UpdateWorshipDepartmentRequest input);

    @DeleteMapping(value = "{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a worship department by it's identifier")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Worship department deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Worship department was not found"),
            @ApiResponse(responseCode = "500", description = "An internal server error was thrown"), })
    void deleteById(@PathVariable(name = "id") String id);
}
