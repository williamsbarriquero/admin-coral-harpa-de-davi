package br.com.evoluwill.chd.admin.infrastructure.fixture;

public final class ApiPathsFixture {

    public static final String HEADER_CONTENT_TYPE = "Content-Type";

    public static final String MEMBERS = "/members";
    public static final String MEMBERS_BY_ID = "/members/{id}";

    public static final String WORSHIP_DEPARTMENTS = "/worship-departments";
    public static final String WORSHIP_DEPARTMENTS_BY_ID = "/worship-departments/{id}";

    public static final String WORSHIP_SERVICES = "/worship-services";
    public static final String WORSHIP_SERVICES_BY_ID = "/worship-services/{id}";

    private ApiPathsFixture() {
    }

    public static String memberLocation(final String id) {
        return MEMBERS + "/" + id;
    }

    public static String worshipDepartmentLocation(final String id) {
        return WORSHIP_DEPARTMENTS + "/" + id;
    }

    public static String worshipServiceLocation(final String id) {
        return WORSHIP_SERVICES + "/" + id;
    }
}
