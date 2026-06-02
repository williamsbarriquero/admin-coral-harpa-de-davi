package br.com.evoluwill.chd.admin.e2e;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.evoluwill.chd.admin.domain.Identifier;
import br.com.evoluwill.chd.admin.domain.member.MemberID;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.infrastructure.config.json.Json;
import br.com.evoluwill.chd.admin.infrastructure.member.models.CreateMemberRequest;
import br.com.evoluwill.chd.admin.infrastructure.member.models.MemberResponse;
import br.com.evoluwill.chd.admin.infrastructure.member.models.UpdateMemberRequest;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models.CreateWorshipDepartmentRequest;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models.UpdateWorshipDepartmentRequest;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models.WorshipDepartmentResponse;

public interface MockDsl {

    MockMvc mvc();

    /**
     * Category
     */
    default ResultActions deleteAWorshipDepartment(final WorshipDepartmentID anId) throws Exception {
        return this.delete("/worship-departments/", anId);
    }

    default WorshipDepartmentID givenAWorshipDepartment(final String aName, final boolean isActive) throws Exception {
        final var aRequestBody = new CreateWorshipDepartmentRequest(aName, isActive);
        final var actualId = this.given("/worship-departments", aRequestBody);
        return WorshipDepartmentID.from(actualId);
    }

    default ResultActions listAllWorshipDepartments() throws Exception {
        final var aRequest = get("/worship-departments")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON);

        return this.mvc().perform(aRequest);
    }

    default WorshipDepartmentResponse retrieveAWorshipDepartment(final WorshipDepartmentID anId) throws Exception {
        return this.retrieve("/worship-departments/", anId, WorshipDepartmentResponse.class);
    }

    default ResultActions updateAWorshipDepartment(final WorshipDepartmentID anId,
            final UpdateWorshipDepartmentRequest aRequest)
            throws Exception {
        return this.update("/worship-departments/", anId, aRequest);
    }

    /**
     * Member
     */
    default ResultActions deleteAMember(final MemberID anId) throws Exception {
        return this.delete("/members/", anId);
    }

    default MemberID givenAMember(
            final String aName,
            final String aPhone,
            final LocalDate aBirthDate,
            final boolean isActive,
            final MemberType aMemberType,
            final List<WorshipDepartmentID> worshipDepartments) throws Exception {
        final var aRequestBody = new CreateMemberRequest(aName, aPhone, aBirthDate, isActive, aMemberType,
                mapTo(worshipDepartments, WorshipDepartmentID::getValue));
        final var actualId = this.given("/members", aRequestBody);
        return MemberID.from(actualId);
    }

    default ResultActions listMembers(final int page, final int perPage) throws Exception {
        return this.list("/members", page, perPage, "", "", "");
    }

    default ResultActions listMembers(final int page, final int perPage, final String search) throws Exception {
        return listMembers(page, perPage, search, "", "");
    }

    default ResultActions listMembers(final int page, final int perPage, final String search, final String sort,
            final String direction) throws Exception {
        return this.list("/members", page, perPage, search, sort, direction);
    }

    default MemberResponse retrieveAMember(final MemberID anId) throws Exception {
        return this.retrieve("/members/", anId, MemberResponse.class);
    }

    default ResultActions updateAMember(final MemberID anId, final UpdateMemberRequest aRequest) throws Exception {
        return this.update("/members/", anId, aRequest);
    }

    default <A, D> List<D> mapTo(final List<A> actual, final Function<A, D> mapper) {
        return actual.stream()
                .map(mapper)
                .toList();
    }

    private String given(final String url, final Object body) throws Exception {
        final var aRequest = post(url)
                // .with(ApiTest.VIDEOS_JWT)
                .contentType(MediaType.APPLICATION_JSON)
                .content(Json.writeValueAsString(body));

        final var response = this.mvc().perform(aRequest)
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse();

        final var header = response.getHeader("Location");
        String actualId = null;
        if (header == null) {
            throw new IllegalStateException("Location header not found");
        } else {
            actualId = header.replace("%s/".formatted(url), "");
        }

        return actualId;
    }

    private ResultActions givenResult(final String url, final Object body) throws Exception {
        final var aRequest = post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .content(Json.writeValueAsString(body));
        // .with(ApiTest.VIDEOS_JWT);

        return this.mvc().perform(aRequest);
    }

    private ResultActions list(
            final String url,
            final int page,
            final int perPage,
            final String search,
            final String sort,
            final String direction) throws Exception {
        final var aRequest = get(url)
                // .with(ApiTest.VIDEOS_JWT)
                .queryParam("page", String.valueOf(page))
                .queryParam("perPage", String.valueOf(perPage))
                .queryParam("search", search)
                .queryParam("sort", sort)
                .queryParam("dir", direction)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON);

        return this.mvc().perform(aRequest);
    }

    private <T> T retrieve(final String url, final Identifier anId, final Class<T> clazz) throws Exception {
        final var applicationJsonUTF8 = new MediaType("application", "json", StandardCharsets.UTF_8);

        final var aRequest = get(url + anId.getValue())
                // .with(ApiTest.VIDEOS_JWT)
                .accept(applicationJsonUTF8)
                .contentType(applicationJsonUTF8);

        final var json = this.mvc().perform(aRequest)
                .andExpect(status().isOk())
                .andReturn()
                .getResponse().getContentAsString();

        return Json.readValue(json, clazz);
    }

    private ResultActions retrieveResult(final String url, final Identifier anId) throws Exception {
        final var aRequest = get(url + anId.getValue())
                // .with(ApiTest.VIDEOS_JWT)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON);

        return this.mvc().perform(aRequest);
    }

    private ResultActions delete(final String url, final Identifier anId) throws Exception {
        final var aRequest = MockMvcRequestBuilders.delete(url + anId.getValue())
                // .with(ApiTest.VIDEOS_JWT)
                .contentType(MediaType.APPLICATION_JSON);

        return this.mvc().perform(aRequest);
    }

    private ResultActions update(final String url, final Identifier anId, final Object aRequestBody) throws Exception {
        final var aRequest = put(url + anId.getValue())
                // .with(ApiTest.VIDEOS_JWT)
                .contentType(MediaType.APPLICATION_JSON)
                .content(Json.writeValueAsString(aRequestBody));

        return this.mvc().perform(aRequest);
    }
}
