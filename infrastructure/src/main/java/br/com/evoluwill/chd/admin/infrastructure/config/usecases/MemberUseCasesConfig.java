package br.com.evoluwill.chd.admin.infrastructure.config.usecases;

import java.util.Objects;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.evoluwill.chd.admin.application.usecases.member.create.CreateMemberUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.create.DefaultCreateMemberUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.delete.DefaultDeleteMemberUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.delete.DeleteMemberUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.retrieve.get.DefaultGetMemberByIdUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.retrieve.get.GetMemberByIdUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.retrieve.list.DefaultListMemberUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.retrieve.list.ListMemberUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.update.DefaultUpdateMemberUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.update.UpdateMemberUseCase;
import br.com.evoluwill.chd.admin.domain.member.MemberGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;

@Configuration
public class MemberUseCasesConfig {

    private final WorshipDepartmentGateway worshipDepartmentGateway;
    private final MemberGateway memberGateway;

    public MemberUseCasesConfig(
            final WorshipDepartmentGateway worshipDepartmentGateway,
            final MemberGateway memberGateway) {
        this.worshipDepartmentGateway = Objects.requireNonNull(worshipDepartmentGateway);
        this.memberGateway = Objects.requireNonNull(memberGateway);
    }

    @Bean
    protected CreateMemberUseCase createMemberUseCase() {
        return new DefaultCreateMemberUseCase(this.worshipDepartmentGateway, this.memberGateway);
    }

    @Bean
    protected UpdateMemberUseCase updateMemberUseCase() {
        return new DefaultUpdateMemberUseCase(this.worshipDepartmentGateway, this.memberGateway);
    }

    @Bean
    protected DeleteMemberUseCase deleteMemberUseCase() {
        return new DefaultDeleteMemberUseCase(this.memberGateway);
    }

    @Bean
    protected GetMemberByIdUseCase getMemberByIdUseCase() {
        return new DefaultGetMemberByIdUseCase(this.memberGateway);
    }

    @Bean
    protected ListMemberUseCase listMemberUseCase() {
        return new DefaultListMemberUseCase(this.memberGateway);
    }
}
