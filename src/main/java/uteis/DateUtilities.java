
package uteis;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.Period;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DateUtilities extends DateFormatter{

	public static LocalDate localDate = LocalDate.now();
	public static LocalTime localTime = LocalTime.now();
	public static LocalDateTime localDateTime = LocalDateTime.now();
	public static ZonedDateTime zonedDateTime = ZonedDateTime.now();
	public static OffsetDateTime offSetDateTime = OffsetDateTime.now();
	public static Instant instant = Instant.now();


    public static List<LocalDate> FERIADOS_NACIONAIS = new ArrayList<>(List.of(
            LocalDate.of(LocalDate.now().getYear(), 1, 1),   // Ano novo
            LocalDate.of(LocalDate.now().getYear(), 4, 21),  // Tiradentes
            LocalDate.of(LocalDate.now().getYear(), 5, 1),   // Dia do Trabalhador
            LocalDate.of(LocalDate.now().getYear(), 9, 7),   // Independência
            LocalDate.of(LocalDate.now().getYear(), 10, 12), // Nossa Senhora Aparecida
            LocalDate.of(LocalDate.now().getYear(), 11, 2),  // Finados
            LocalDate.of(LocalDate.now().getYear(), 11, 15), // Proclamação da República
            LocalDate.of(LocalDate.now().getYear(), 12, 25)  // Natal
       ));
     

	/**
	 * Retorna a data atual formatada de acordo com o formato e localidade fornecidos.
	 *
	 * @param formato O padrao de formatacao para a data.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return A data atual formatada como uma string.
	 */
	public static String getDataAtual(String formato, Locale...locale) {
		return formatarData(localDateTime.toString(), formato, locale);
	}

	/**
	 * Retorna o dia posterior formatada com base na data atual, no formato e localidade fornecidos.
	 *
	 * @param formato O padrao de formatacao para a data.
	 * @param incremento O numero de dias a serem adicionados a data atual. 
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return A data posterior formatada como uma string.
	 */
	public static String getDiaPosterior(String formato, int incremento, Locale...locale) {
		return getDiaPosterior(localDateTime.toString(), formato, incremento, locale);
	}

	/**
	 * Retorna o dia posterior formatada com base na data fornecida, no formato e localidade fornecidos.
	 *
	 * @param data A data base a ser incrementada.
	 * @param formato O padrao de formatacao para a data.
	 * @param incremento O numero de dias a serem adicionados a data base.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return A data posterior formatada como uma string.
	 */
	public static String getDiaPosterior(String data, String formato, int incremento, Locale...locale) {
		return formatarData(getTemporal(data, locale).plus(Period.ofDays(incremento)).toString(), formato, locale);
	}

	/**
	 * Retorna o dia anterior formatada com base na data atual, no formato e localidade fornecidos.
	 *
	 * @param formato O padrao de formatacao da data.
	 * @param incremento O numero de dias a serem subtraidos da data atual.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return A data anterior formatada como uma string.
	 */
	public static String getDiaAnterior(String formato, int incremento, Locale...locale) {
		return getDiaAnterior(localDateTime.toString(), formato, incremento, locale);
	}

	/**
	 * Retorna o dia anterior formatada com base na data fornecida, no formato e localidade fornecidos.
	 *
	 * @param data A data base a ser decrementada.
	 * @param formato O padrao de formatacao da data.
	 * @param incremento O numero de dias a serem subtraidos da data base.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return A data anterior formatada como uma string.
	 */
	public static String getDiaAnterior(String data, String formato, int incremento, Locale...locale) {
		return formatarData(getTemporal(data, locale).minus(Period.ofDays(incremento)).toString(), formato, locale);
	}
	
	/**
	 * Retorna o mes posterior formatado com base na data atual, no formato e localidade fornecidos.
	 *
	 * @param formato O padrao de formatacao da data.
	 * @param incremento O numero de meses a serem adicionados a data atual.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O mes posterior formatado como uma string.
	 */
	public static String getMesPosterior(String formato, int incremento, Locale...locale) {
		return getMesPosterior(localDateTime.toString(), formato, incremento, locale);
	}
	
	/**
	 * Retorna o mes posterior formatado com base na data fornecida, no formato e localidade fornecidos.
	 *
	 * @param data A data base a ser incrementada.
	 * @param formato O padrao de formatacao da data.
	 * @param incremento O numero de meses a serem adicionados a data base.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O mes posterior formatado como uma string.
	 */
	public static String getMesPosterior(String data, String formato, int incremento, Locale...locale) {
		return formatarData(getTemporal(data, locale).plus(Period.ofMonths(incremento)).toString(), formato, locale);
	}
	
	/**
	 * Retorna o mes anterior formatado com base na data atual, no formato e localidade fornecidos.
	 *
	 * @param formato O padrao de formatacao da data.
	 * @param incremento O numero de meses a serem subtraidos da data atual.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O mes anterior formatado como uma string.
	 */
	public static String getMesAnterior(String formato, int incremento, Locale...locale) {
		return getMesAnterior(localDateTime.toString(), formato, incremento, locale);
	}
	
	/**
	 * Retorna o mes anterior formatado com base na data fornecida, no formato e localidade fornecidos.
	 *
	 * @param data A data base a ser decrementada.
	 * @param formato O padrao de formatacao da data.
	 * @param incremento O numero de meses a serem subtraidos da data base.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O mes anterior formatado como uma string.
	 */
	public static String getMesAnterior(String data, String formato, int incremento, Locale...locale) {
		return formatarData(getTemporal(data, locale).minus(Period.ofMonths(incremento)).toString(), formato, locale);
	}

	/**
	 * Retorna o ano posterior formatado com base na data atual, no formato e localidade fornecidos.
	 *
	 * @param formato O padrao de formatacao da data.
	 * @param incremento O numero de anos a serem adicionados a data atual.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O ano posterior formatado como uma string.
	 */
	public static String getAnoPosterior(String formato, int incremento, Locale...locale) {
		return getAnoPosterior(localDateTime.toString(), formato, incremento, locale);
	}
	
	/**
	 * Retorna o ano posterior formatado com base na data fornecida, no formato e localidade fornecidos.
	 *
	 * @param data A data base a ser incrementada.
	 * @param formato O padrao de formatacao da data.
	 * @param incremento O numero de anos a serem adicionados a data base.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O ano posterior formatado como uma string.
	 */
	public static String getAnoPosterior(String data, String formato, int incremento, Locale...locale) {
		return formatarData(getTemporal(data, locale).plus(Period.ofYears(incremento)).toString(), formato, locale);
	}
	
	/**
	 * Retorna o ano anterior formatado com base na data atual, no formato e localidade fornecidos.
	 *
	 * @param formato O padrao de formatacao da data.
	 * @param incremento O numero de anos a serem subtraidos da data atual.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O ano anterior formatado como uma string.
	 */
	public static String getAnoAnterior(String formato, int incremento, Locale...locale) {
		return getAnoAnterior(localDateTime.toString(), formato, incremento, locale);
	}
	
	/**
	 * Retorna o ano anterior formatado com base na data fornecida, no formato e localidade fornecidos.
	 *
	 * @param data A data base a ser decrementada.
	 * @param formato O padrao de formatacao da data.
	 * @param incremento O numero de anos a serem subtraidos da data base.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O ano anterior formatado como uma string.
	 */
	public static String getAnoAnterior(String data, String formato, int incremento, Locale...locale) {
		return formatarData(getTemporal(data, locale).minus(Period.ofYears(incremento)).toString(), formato, locale);
	}

	/**
	 * Retorna o primeiro dia do mes atual no formato padrao ISO (yyyy-MM-dd)
	 * 
	 * @return O primeiro dia do mes atual como uma string.
	 */
	public static String getPrimeiroDiaMes() {
		return localDateTime.with(TemporalAdjusters.firstDayOfMonth()).toString();
	}

	/**
	 * Retorna o primeiro dia do mes atual formatado de acordo com o formato e localidade fornecidos.
	 *
	 * @param formato O padrao de formatacao da data.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O primeiro dia do mes atual formatado como uma string.
	 */
	public static String getPrimeiroDiaMes(String formato, Locale...locale) {
		return getPrimeiroDiaMes(localDateTime.with(TemporalAdjusters.firstDayOfMonth()).toString(), formato, locale);
	}
	
	/**
	 * Retorna o primeiro dia do mes com base na data fornecida, formatado de acordo com o formato e localidade fornecidos.
	 *
	 * @param data A data base para determinar o primeiro dia do mes.
	 * @param formato O padrao de formatacao da data.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O primeiro dia do mes formatado como uma string.
	 */
	public static String getPrimeiroDiaMes(String data, String formato, Locale...locale) {
		return formatarData(setLocalDate(data, locale).with(TemporalAdjusters.firstDayOfMonth()).toString(), formato, locale);
	}

	/**
	 * Retorna o ultimo dia do mes atual no formato padrao ISO (yyyy-MM-dd).
	 *
	 * @return O ultimo dia do mes atual como uma string.
	 */
	public static String getUltimoDiaMes() {
		return localDateTime.with(TemporalAdjusters.lastDayOfMonth()).toString();
	}

	/**
	 * Retorna o ultimo dia do mes atual formatado de acordo com o formato e localidade fornecidos.
	 *
	 * @param formato O padrao de formatacao da data.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O ultimo dia do mes atual formatado como uma string.
	 */
	public static String getUltimoDiaMes(String formato, Locale...locale) {
		return getUltimoDiaMes(localDateTime.with(TemporalAdjusters.lastDayOfMonth()).toString(), formato, locale);
	}

	/**
	 * Retorna o ultimo dia do mes com base na data fornecida, formatado de acordo com o formato e localidade fornecidos.
	 *
	 * @param data A data base para determinar o ultimo dia do mes.
	 * @param formato O padrao de formatacao da data.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O ultimo dia do mes formatado como uma string.
	 */
	public static String getUltimoDiaMes(String data, String formato, Locale...locale) {
		return formatarData(setLocalDate(data, locale).with(TemporalAdjusters.lastDayOfMonth()).toString(), formato, locale);
	}
	
	/**
	 * Retorna o primeiro dia da semana (segunda-feira) a partir da data atual no formato padrao ISO (yyyy-MM-dd).
	 *
	 * @return O primeiro dia da semana (segunda-feira) como uma string.
	 */
	public static String getPrimeiroDiaSemana() {
		return localDateTime.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toString();
	}

	/**
	 * Retorna o primeiro dia da semana (segunda-feira) a partir da data atual formatado de acordo com o formato e localidade fornecidos.
	 *
	 * @param formato O padrao de formatacao da data.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O primeiro dia da semana (segunda-feira) formatado como uma string.
	 */
	public static String getPrimeiroDiaSemana(String formato, Locale...locale) {
		return getPrimeiroDiaSemana(localDateTime.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toString(), formato, locale);
	}
	
	/**
	 * Retorna o primeiro dia da semana (segunda-feira) com base na data fornecida, formatado de acordo com o formato e localidade fornecidos.
	 *
	 * @param data A data base para determinar o primeiro dia da semana.
	 * @param formato O padrao de formatacao da data.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O primeiro dia da semana (segunda-feira) formatado como uma string.
	 */
	public static String getPrimeiroDiaSemana(String data, String formato, Locale...locale) {
		return formatarData(setLocalDate(data, locale).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toString(), formato, locale);
	}

	/**
	 * Retorna o ultimo dia da semana (domingo) a partir da data atual no formato padrao ISO (yyyy-MM-dd).
	 *
	 * @return O ultimo dia da semana (domingo) como uma string.
	 */
	public static String getUltimoDiaSemana() {
		return localDateTime.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).toString();
	}

	/**
	 * Retorna o ultimo dia da semana (domingo) a partir da data atual formatado de acordo com o formato e localidade fornecidos.
	 *
	 * @param formato O padrao de formatacao da data.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O ultimo dia da semana (domingo) formatado como uma string.
	 */
	public static String getUltimoDiaSemana(String formato, Locale...locale) {
		return getUltimoDiaSemana(localDateTime.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).toString(), formato, locale);
	}
	
	/**
	 * Retorna o ultimo dia da semana (domingo) com base na data fornecida, formatado de acordo com o formato e localidade fornecidos.
	 *
	 * @param data A data base para determinar o ultimo dia da semana.
	 * @param formato O padrao de formatacao da data.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O ultimo dia da semana (domingo) formatado como uma string.
	 */
	/**
	 * @param data
	 * @param formato
	 * @param locale
	 * @return
	 */
	public static String getUltimoDiaSemana(String data, String formato, Locale...locale) {
		return formatarData(setLocalDate(data, locale).with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).toString(), formato, locale);
	}

	/**
	 * Retorna o minuto incrementado baseado na data e hora atuais, formatado conforme o padrao e localidade fornecidos.
	 *
	 * @param formato O padrao de formatacao para a data e hora.
	 * @param minuto O numero de minutos a serem adicionados a data e hora atuais.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return A data e hora com o minuto incrementado formatada como uma string.
	 */
	public static String getMinutoIncrementado(String formato, int minuto, Locale... locale) {
		return formatarData(localDateTime.plusMinutes(minuto).toString(), formato, locale);
	}
	
	/**
	 * Calcula a diferenca em dias entre duas datas fornecidas.
	 *
	 * @param dtInicio A data de inicio.
	 * @param dtFim A data de fim.
	 * @return A diferenca em dias entre as duas datas como uma string.
	 */
	public static String calcularDiferencaEntreDatas(String dtInicio, String dtFim) {
		return String.valueOf(ChronoUnit.DAYS.between(setLocalDate(formatarData(dtInicio, "dd-MM-yyyy")), setLocalDate(formatarData(dtFim, "dd-MM-yyyy"))));
	}

	/**
	 * Retorna o proximo dia util formatado de acordo com o formato e localidade fornecidos, a partir da data atual.
	 *
	 * @param formato O padrao de formatacao da data.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O proximo dia util formatado como uma string.
	 */
	public static String getProximoDiaUtil(String formato, Locale... locale) {
		return getProximoDiaUtil(localDateTime.toString(), formato, locale);
	}

	/**
	 * Retorna o proximo dia util formatado de acordo com o formato e localidade fornecidos, a partir da data fornecida.
	 *
	 * @param data A data base para determinar o proximo dia util.
	 * @param formato O padrao de formatacao da data.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O proximo dia util formatado como uma string.
	 */
	public static String getProximoDiaUtil(String data, String formato, Locale... locale) {
		LocalDate nextDay = setLocalDate(data, locale).plusDays(1);
		while (!isDiaUtil(nextDay)) {
			nextDay = nextDay.plusDays(1);
		}
		return formatarData(nextDay.toString(), formato, locale);
	}
	
	/**
	 * Retorna o proximo dia util conforme o incremento de dias solicitado.
	 *
	 * @param formato O padrao de formatacao da data.
	 * @param incremento A quantidade de dias para o proximo dia util
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O proximo dia util formatado como uma string.
	 */
	public static String getProximoDiaUtil(String formato, int incremento, Locale... locale) {
		return getProximoDiaUtil(localDateTime.toString(), formato, incremento, locale);
	}
	
	/**
	 * Retorna o proximo dia util conforme o incremento de dias solicitado., a partir da data fornecida.
	 *
	 * @param data A data base para determinar o proximo dia util.
	 * @param formato O padrao de formatacao da data.
	 * @param incremento A quantidade de dias para o proximo dia util
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O proximo dia util formatado como uma string.
	 */
	public static String getProximoDiaUtil(String data, String formato, int incremento, Locale... locale) {
		LocalDate nextDay = setLocalDate(getProximoDiaUtil(data, formato), locale).plusDays(incremento);
		while (!isDiaUtil(nextDay)) {
			nextDay = nextDay.plusDays(1);
		}
		return formatarData(nextDay.toString(), formato, locale);
	}
	
	/**
	 * Retorna o dia util anterior formatado de acordo com o formato e localidade fornecidos, a partir da data atual.
	 *
	 * @param formato O padrao de formatacao da data.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O dia util anterior formatado como uma string.
	 */
	public static String getDiaUtilAnterior(String formato, Locale... locale) {
		return getDiaUtilAnterior(localDateTime.toString(), formato, locale);
	}

	/**
	 * Retorna o dia util anterior formatado de acordo com o formato e localidade fornecidos, a partir da data fornecida.
	 *
	 * @param data A data base para determinar o dia util anterior.
	 * @param formato O padrao de formatacao da data.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O dia util anterior formatado como uma string.
	 */
	public static String getDiaUtilAnterior(String data, String formato, Locale... locale) {
		LocalDate nextDay = setLocalDate(data, locale).minusDays(1);
		while (!isDiaUtil(nextDay)) {
			nextDay = nextDay.minusDays(1);
		}
		return formatarData(nextDay.toString(), formato, locale);
	}
	
	/**
	 * Retorna dia util anterior conforme o incremento de dias solicitado.
	 *
	 * @param formato O padrao de formatacao da data.
	 * @param incremento A quantidade de dias para o dia util anterior
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O dia util anterior formatado como uma string.
	 */
	public static String getDiaUtilAnterior(String formato, int incremento, Locale... locale) {
		return getDiaUtilAnterior(localDateTime.toString(), formato, incremento, locale);
	}
	
	/**
	 * Retorna o dia util anterior conforme o incremento de dias solicitado., a partir da data fornecida.
	 *
	 * @param data A data base para determinar o dia util anterior.
	 * @param formato O padrao de formatacao da data.
	 * @param incremento A quantidade de dias para o dia util anterior
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O dia util anterior formatado como uma string.
	 */
	public static String getDiaUtilAnterior(String data, String formato, int incremento, Locale... locale) {
		LocalDate nextDay = setLocalDate(getDiaUtilAnterior(data, formato), locale).minusDays(incremento);
		while (!isDiaUtil(nextDay)) {
			nextDay = nextDay.minusDays(1);
		}
		return formatarData(nextDay.toString(), formato, locale);
	}
	

	/**
	 * Retorna o proximo dia nao util formatado de acordo com o formato e localidade fornecidos, a partir da data atual.
	 *
	 * @param formato O padrao de formatacao da data.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O proximo dia nao util formatado como uma string.
	 */
	public static String getProximoDiaNaoUtil(String formato, Locale... locale) {
		return getProximoDiaNaoUtil(localDateTime.toString(), formato, locale);
	}

	/**
	 * Retorna o proximo dia nao util formatado de acordo com o formato e localidade fornecidos, a partir da data fornecida.
	 *
	 * @param data A data base para determinar o proximo dia nao util.
	 * @param formato O padrao de formatacao da data.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O proximo dia nao util formatado como uma string.
	 */
	public static String getProximoDiaNaoUtil(String data, String formato, Locale... locale) {
		LocalDate nextDay = setLocalDate(data, locale).plusDays(1);
		while (!isFimSemana(nextDay)) {
			nextDay = nextDay.plusDays(1);
		}
		return formatarData(nextDay.toString(), formato, locale);
	}
	
	
	/**
	 * Retorna o proximo dia nao util conforme o incremento de dias solicitado.
	 *
	 * @param formato O padrao de formatacao da data.
	 * @param incremento A quantidade de dias para o proximo dia util
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O proximo dia util formatado como uma string.
	 */
	public static String getProximoDiaNaoUtil(String formato, int incremento, Locale... locale) {
		return getProximoDiaNaoUtil(localDateTime.toString(), formato, incremento, locale);
	}
	
	/**
	 * Retorna o proximo dia nao util conforme o incremento de dias solicitado., a partir da data fornecida.
	 *
	 * @param data A data base para determinar o proximo dia util.
	 * @param formato O padrao de formatacao da data.
	 * @param incremento A quantidade de dias para o proximo dia util
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O proximo dia util formatado como uma string.
	 */
	public static String getProximoDiaNaoUtil(String data, String formato, int incremento, Locale... locale) {
		LocalDate nextDay = setLocalDate(getProximoDiaNaoUtil(data, formato), locale).plusDays(incremento);
		while (!isFimSemana(nextDay)) {
			nextDay = nextDay.plusDays(1);
		}
		return formatarData(nextDay.toString(), formato, locale);
	}
	

	/**
	 * Retorna o proximo feriado formatado de acordo com o formato e localidade fornecidos, a partir da data atual.
	 *
	 * @param formato O padrao de formatacao da data.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O proximo feriado formatado como uma string.
	 */
	public static String getProximoFeriado(String formato, Locale... locale) {
		return getProximoFeriado(localDateTime.toString(), formato, locale);
	}

	/**
	 * Retorna o proximo feriado formatado de acordo com o formato e localidade fornecidos, a partir da data fornecida.
	 *
	 * @param data A data base para determinar o proximo feriado.
	 * @param formato O padrao de formatacao da data.
	 * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
	 * @return O proximo feriado formatado como uma string ou null se nao houver feriado futuro.
	 */
	public static String getProximoFeriado(String data, String formato, Locale... locale) {
		return FERIADOS_NACIONAIS.stream()
				.filter(feriado -> feriado.isAfter(setLocalDate(data, locale)))
				.findFirst()
				.map(feriado -> formatarData(feriado.toString(), formato, locale))
				.orElse(null);
	}

	/**
	 * Verifica se a data fornecida e um dia util, desconsiderando finais de semana e feriados nacionais.
	 *
	 * @param date A data a ser verificada.
	 * @return true se a data for um dia util, false caso contrario.
	 */
	public static boolean isDiaUtil(Temporal date) {
		LocalDate localDate = LocalDate.from(date);
		return !isFimSemana(localDate) && !FERIADOS_NACIONAIS.contains(localDate);
	}

	/**
	 * Verifica se a data fornecida e um final de semana (sabado ou domingo).
	 *
	 * @param date A data a ser verificada.
	 * @return true se a data for um final de semana, false caso contrario.
	 */
	public static boolean isFimSemana(LocalDate date) {
		DayOfWeek dayOfWeek = date.getDayOfWeek();
		return dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
	}
}
