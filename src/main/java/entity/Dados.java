package entity;

public class Dados {

    private String cooperativa;
    private String instituicao;

    public String getCooperativa() {
        return cooperativa;
    }
    
    public String getInstituicao() {
        return instituicao;
    }

    @Override
    public String toString() {
        return "Dados{" +
                "cooperativa='" + cooperativa + '\'' +
                '}';
    }
}
