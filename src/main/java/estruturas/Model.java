package estruturas;

public class Model{
	String nome = "";
	int valor = 0;
	Dominio dom;

	public enum Dominio{
		Alfanumeric,
		Numeric,
		Data,
		Logico,
		Geral;
	}
	/**
	 * Classe modelo para particoes da estrutura
	 *
	 */
	public Model(String nm, int qt, Dominio dom){
		setNome(nm);
		setValor(qt);
		setDom(dom);
	}

	public String getNome() {
		return nome;
	}
	public void setNome(String nome) {
		this.nome = nome;
	}
	public int getValor() {
		return valor;
	}
	public void setValor(int valor) {
		this.valor = valor;
	}

	public Dominio getDom() {
		return dom;
	}

	public void setDom(Dominio dom) {
		this.dom = dom;
	}

}
