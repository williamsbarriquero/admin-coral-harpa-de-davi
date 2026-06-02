package br.com.evoluwill.chd.admin.application.usecases;

public abstract class UseCase<I, O> {

    public abstract O execute(I input);
}
