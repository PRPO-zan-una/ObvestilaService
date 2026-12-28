package si.prodriver.api.email;

public class NeuspesnoPosiljanjeEmailaException extends RuntimeException {

    public NeuspesnoPosiljanjeEmailaException(String sporocilo, Throwable vzrok) {
        super(sporocilo, vzrok);
    }
}
