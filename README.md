# Sicoob  Framework de Testes

Framework de soluções de testes automatizados 

A solução foi projetada para atender os mais variados projetos de testes, independentemente do Sistema Operacional, Plataforma, Browser ou fabricante de dispositivos.
Atualmente suportamos as tecnologias WEB, Mobile e API Rest, usando as bibliotecas Selenium, Appium e RestAssured como núcleo de interação com os testes.

**Benefícios da adoção do Framework:**
- Projetos desacoplados
- Elimina duplicação de código
- Arquitetura padronizada
- Modularização de dependências
- Propagação de evoluções de maneira universal
- Construção de driver já abstraído no Framework
- Abstração dos métodos "actions"
- Multiplataformas e SO
- Opensource
- Execuções paralelas, concorrentes e sequenciais
- Alta disponibilidade
- Rapidez na execução
- Confiança nos resultados
- Alta cobertura
- Abrange várias estratégias de testes;
- Origem de massa de testes dinâmica (xls, json ou DB)

![](../img/Diagrama.png)


## Instalação

**Obtido do Nexus Sicoob**

Maven Dependencies
```xml
        <properties>
        		<frameworkTest.version>LAST_VERSION</frameworkTest.version>
        </properties>
        
	<dependencies>
		<dependency>
            <groupId>br.sicoob.homologacao</groupId>
            <artifactId>frameworkTest</artifactId>
			<version>${frameworkTest.version}</version>
		</dependency>
	</dependencies>
```
## Componentes e Dependências
Todas as tecnologias aplicadas no Framework são openSource

![](../img/Dependencies.png)

## Arquitetura e Solução
Mapeamento de nodes e demais alvos de execução dos testes.

![](../img/Infraestrutura_Execucao.png)

## Infraestrutura de Execução dos Testes
Disposição do ecossistema de recursos disponíveis no Selenium Grid.

![](../img/Topografia.png)


## Tecnologias e Bibliotecas
* [Eclipse](https://www.eclipse.org/)
* [Java](https://www.java.com/pt_BR/)
* [Maven (Dependency Manager)](https://maven.apache.org/)
* [Nexus Repository](https://www.sonatype.com/product-nexus-repository)
* [Selenium WebDriver](https://www.selenium.dev/)
* [Selenium Server](https://www.selenium.dev/)
* [Allure Framework](http://allure.qatools.ru/)
* [Log4j](https://logging.apache.org/log4j/2.x/)
* [TestNG](https://testng.org/doc/)
* [Appium (Inspetor e Server)](http://appium.io/)
* [UIAutomator2](https://github.com/appium/appium-uiautomator2-driver)
* [Android Studio](https://developer.android.com/studio)
* [XCode](https://developer.apple.com/xcode/)
* [GitLab](https://about.gitlab.com/)
* [Jenkins](https://www.jenkins.io/)
* [Rest-Assured](http://rest-assured.io/)
* [Json](https://www.json.org/json-pt.html)
* [JDBC](https://www.oracle.com/br/database/technologies/appdev/jdbc.html)

## Arquitetura de Projetos Derivados do Framework
Todos os projetos baseados no framework deve implementar todas as camadas abaixo:

![](../img/Archtype.png)

## Código fonte

* [Git](http://git.sicoob.com.br/homologacao/Sicoob_FrameworkTests.git) - Framework

## Licence

Uso completo ou parcial, deve ser feito somente em ambiente de desenvolvimento Sicoob ou com autorização da instituição.

![](../img/sicoob.png)

