package uteis;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import java.time.temporal.UnsupportedTemporalTypeException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Classe utilitaria para formatacao e analise de datas.
 */
public class DateFormatter {

	protected static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("pt-BR");

    private static final Map<Class<? extends Temporal>, Function<Temporal, LocalDate>> TEMPORAL_TO_LOCALDATE = Map.ofEntries(
            Map.entry(ZonedDateTime.class, t -> ((ZonedDateTime) t).toLocalDate()),
            Map.entry(OffsetDateTime.class, t -> ((OffsetDateTime) t).toLocalDate()),
            Map.entry(LocalDateTime.class, t -> ((LocalDateTime) t).toLocalDate()),
            Map.entry(LocalDate.class, t -> (LocalDate) t)
        );
    
    private static final Map<Class<? extends Temporal>, Function<Temporal, LocalDateTime>> TEMPORAL_TO_LOCALDATETIME = Map.ofEntries(
    	    Map.entry(ZonedDateTime.class, t -> ((ZonedDateTime) t).toLocalDateTime()),
    	    Map.entry(OffsetDateTime.class, t -> ((OffsetDateTime) t).toLocalDateTime()),
    	    Map.entry(LocalDateTime.class, t -> (LocalDateTime) t),
    	    Map.entry(LocalDate.class, t -> {
    	        LocalDate localDate = (LocalDate) t;
    	        LocalTime currentTime = LocalTime.now(); // Obtem a hora atual
    	        return localDate.atTime(currentTime); // Combina a data com a hora atual
    	    })
    	);

    private static final Map<Class<? extends Temporal>, Function<Temporal, ZonedDateTime>> TEMPORAL_TO_ZONEDDATETIME = Map.ofEntries(
    	    Map.entry(ZonedDateTime.class, t -> (ZonedDateTime) t),
    	    Map.entry(OffsetDateTime.class, t -> ((OffsetDateTime) t).toZonedDateTime()),
    	    Map.entry(LocalDateTime.class, t -> ((LocalDateTime) t).atZone(ZoneId.of("America/Sao_Paulo"))),
    	    Map.entry(LocalDate.class, t -> {
    	        LocalDate localDate = (LocalDate) t;
    	        LocalDateTime localDateTime = localDate.atTime(LocalTime.now());
    	        return localDateTime.atZone(ZoneId.of("America/Sao_Paulo"));
    	    })
    	);
    
    private static final Map<Class<? extends Temporal>, Function<Temporal, OffsetDateTime>> TEMPORAL_TO_OFFSETDATETIME = Map.ofEntries(
    	    Map.entry(OffsetDateTime.class, t -> (OffsetDateTime) t),
    	    Map.entry(ZonedDateTime.class, t -> ((ZonedDateTime) t).toOffsetDateTime()),
    	    Map.entry(LocalDateTime.class, t -> ((LocalDateTime) t).atOffset((ZoneOffset) ZoneId.of("America/Sao_Paulo"))), // Use a ZoneOffset default ou ajuste conforme necessario
    	    Map.entry(LocalDate.class, t -> {
    	        LocalDate localDate = (LocalDate) t;
    	        LocalDateTime localDateTime = localDate.atTime(LocalTime.now());
    	        return localDateTime.atOffset((ZoneOffset) ZoneId.of("America/Sao_Paulo"));
    	    })
    	);

	private static final Map<Class<? extends Temporal>, Function<Temporal, Instant>> TEMPORAL_TO_INSTANT = Map.ofEntries(
		    Map.entry(ZonedDateTime.class, t -> ((ZonedDateTime) t).toInstant()),
		    Map.entry(OffsetDateTime.class, t -> ((OffsetDateTime) t).toInstant()),
		    Map.entry(LocalDateTime.class, t -> ((LocalDateTime) t).atZone(ZoneId.systemDefault()).toInstant()), // Assume o fuso horario padrao
		    Map.entry(LocalDate.class, t -> {
		        LocalDate localDate = (LocalDate) t;
		        LocalDateTime localDateTime = localDate.atTime(LocalTime.now()); // Combina a data com a hora atual
		        return localDateTime.atZone(ZoneId.systemDefault()).toInstant(); // Assume o fuso horario padrao
		    })
		);

	private static final Map<String, DateTimeFormatter> FORMATTERS = Map.ofEntries(
			// LocalDate patterns
			Map.entry("yyyyMMdd", DateTimeFormatter.ofPattern("yyyyMMdd")),
			Map.entry("ddMMyyyy", DateTimeFormatter.ofPattern("ddMMyyyy")),
			Map.entry("MMddyyyy", DateTimeFormatter.ofPattern("MMddyyyy")),
			Map.entry("yyyy-MM-dd", DateTimeFormatter.ofPattern("yyyy-MM-dd")),
			Map.entry("dd-MM-yyyy", DateTimeFormatter.ofPattern("dd-MM-yyyy")),
			Map.entry("dd/MM/yyyy", DateTimeFormatter.ofPattern("dd/MM/yyyy")),
			Map.entry("MM/dd/yyyy", DateTimeFormatter.ofPattern("MM/dd/yyyy")),
			Map.entry("MMMM d, yyyy", DateTimeFormatter.ofPattern("MMMM d, yyyy")),

			// LocalDateTime patterns
			Map.entry("yyyyMMddHHmmss", DateTimeFormatter.ofPattern("yyyyMMddHHmmss")),
			Map.entry("yyyy-MM-dd HH:mm:ss", DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
			Map.entry("dd-MM-yyyy HH:mm:ss", DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")),
			Map.entry("dd/MM/yyyy HH:mm:ss", DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")),
			Map.entry("yyyy-MM-dd'T'HH:mm:ss", DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")),
			Map.entry("yyyy-MM-dd'T'HH:mm:ss[.n]", DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss[.n]")),
			Map.entry("uuuu-MM-dd'T'HH:mm:ss[.n]", DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss[.n]")),
			Map.entry("yyyy-MM-dd'T'HH:mm[:ss[.SSS]]", DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm[:ss[.SSS]]")),
			Map.entry("uuuu-MM-dd'T'HH:mm:ss.SSSSSSSSSXXX'['VV']'", DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSSSSSSSSXXX'['VV']'")),

			// ZonedDateTime & OffsetDateTime patterns
			Map.entry("yyyy-MM-dd[XXX]", DateTimeFormatter.ofPattern("yyyy-MM-dd[XXX]")),
			Map.entry("yyyy-MM-dd'T'HH:mm:ss'Z'", DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")),
			Map.entry("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")),
			Map.entry("yyyy-MM-dd'T'HH:mm:ss.SSSSXXX", DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSXXX")),
			Map.entry("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSXXX")),
			Map.entry("yyyy.MM.dd 'AD at' HH:mm:ss z", DateTimeFormatter.ofPattern("yyyy.MM.dd 'AD at' HH:mm:ss z")),
			Map.entry("yyyy-MM-dd'T'HH:mm[:ss[.SSS]][XXX][[VV]]", DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm[:ss[.SSS]][XXX][[VV]]")),
			Map.entry("uuuu-MM-dd'T'HH:mm:ss.SSSSXXX", DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSSSXXX")),
			Map.entry("uuuu-MM-dd'T'HH:mm:ss.SSSSSSSSSX", DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSSSSSSSSX")),
			Map.entry("uuuu-MM-dd'T'HH:mm:ss.SSSSSSSSSXXX", DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSSSSSSSSXXX")),
			Map.entry("MMM d yyyy HH:mm:ss", DateTimeFormatter.ofPattern("MMM d yyyy HH:mm:ss")),
			Map.entry("MMM d yyyy HH:mm:ss z", DateTimeFormatter.ofPattern("MMM d yyyy HH:mm:ss z")),
			Map.entry("EEE, MMM d, ''yy", DateTimeFormatter.ofPattern("EEE, MMM d, ''yy")),
			Map.entry("EEE, d MMM yyyy HH:mm:ss Z", DateTimeFormatter.ofPattern("EEE, d MMM yyyy HH:mm:ss Z")),
			Map.entry("EEE MMM d yyyy HH:mm:ss zzzz", DateTimeFormatter.ofPattern("EEE MMM d yyyy HH:mm:ss zzzz")),
			Map.entry("EEE MMM d yyyy HH:mm:ss 'GMT'X (zzzz)", DateTimeFormatter.ofPattern("EEE MMM d yyyy HH:mm:ss 'GMT'X (zzzz)")),
			Map.entry("EEE MMM d yyyy HH:mm:ss 'GMT'XXX (zzzz)", DateTimeFormatter.ofPattern("EEE MMM d yyyy HH:mm:ss 'GMT'XXX (zzzz)")),
			Map.entry("dd 'de' MMMM 'de' yyyy 'as' HH:mm:ss", DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy 'as' HH:mm:ss")),
			Map.entry("dd 'de' MMMM 'de' yyyy", DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy")),
			Map.entry("MMM dd, yyyy, h:mm:ss a", DateTimeFormatter.ofPattern("MMM dd, yyyy, h:mm:ss a")),
			Map.entry("MMM dd yyyy h:mm:ss a", DateTimeFormatter.ofPattern("MMM dd yyyy h:mm:ss a"))
			);

	
    /**
     * Retorna o `Locale` atual. Se um `Locale` for fornecido, ele e retornado; caso contrario, o `Locale` padrao do sistema e retornado.
     *
     * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
     * @return O `Locale` a ser utilizado.
     */
	private static Locale currentLocale(Locale... locale) {
		return locale.length > 0 ? locale[0] : DEFAULT_LOCALE;
	}

    /**
     * Cria e retorna um `DateTimeFormatter` baseado no padrao fornecido e no `Locale` especificado.
     *
     * @param formato O padrao de formatacao.
     * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
     * @return O `DateTimeFormatter` criado.
     */
	public static DateTimeFormatter formatterDate(String formato, Locale... locale) {
		return DateTimeFormatter.ofPattern(formato, currentLocale(locale));
	}

    /**
     * Formata um `TemporalAccessor` usando o padrao e o `Locale` fornecidos.
     *
     * @param date A data a ser formatada.
     * @param pattern O padrao de formatacao.
     * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
     * @return A data formatada como string.
     * @throws IllegalArgumentException Se o padrao for invalido ou houver um erro ao formatar.
     */
	protected static String formatterDate(TemporalAccessor date, String pattern, Locale... locale) {
		DateTimeFormatter formatter;
		try {
			formatter = formatterDate(pattern, locale);
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("Invalid pattern: " + pattern, e);
		}

		try {
			return formatter.format(date);
		} catch (UnsupportedTemporalTypeException e) {
			throw new IllegalArgumentException("Error formatting date with pattern: " + pattern, e);
		}
	}

	
    /**
     * Identifica e retorna um `TemporalAccessor` que corresponde ao padrao de data fornecido.
     *
     * @param dateStr A string da data a ser analisada.
     * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
     * @return O objeto de data identificado.
     * @throws IllegalArgumentException Se a string de data nao puder ser analisada com os padroes conhecidos.
     */
	protected static TemporalAccessor identificarDatePattern(String dateStr, Locale... locale) {
	    Locale currentLocale = currentLocale(locale);
	    return FORMATTERS.entrySet().stream()
	        .filter(entry -> {
	            if (currentLocale.equals(Locale.forLanguageTag("pt-BR"))) {
	                return !(entry.getKey().equals("MMddyyyy") || entry.getKey().equals("MM/dd/yyyy") || entry.getKey().equals("yyyy-dd-MM"));
	            }
	            return true;
	        })
	        .map(entry -> parseFormatter(dateStr, entry.getValue(), currentLocale))
	        .filter(Objects::nonNull)
	        .findFirst()
	        .orElseThrow(() -> new IllegalArgumentException("Date string could not be parsed with known patterns."));
	}

    /**
     * Tenta analisar a string de data usando um `DateTimeFormatter` especifico. Tenta diferentes tipos de `TemporalAccessor` ate encontrar uma correspondencia.
     *
     * @param data A string da data a ser analisada.
     * @param formatter O formatador a ser usado.
     * @param locale O `Locale` a ser usado.
     * @return O objeto de data analisado ou `null` se nao for possivel analisar.
     */
	private static TemporalAccessor parseFormatter(String dateStr, DateTimeFormatter formatter, Locale locale) {
        // Lista de funcoes de parsing na ordem desejada
        List<Function<String, TemporalAccessor>> parsers = Arrays.asList(
                str -> ZonedDateTime.parse(str, formatter.withLocale(locale)),
                str -> OffsetDateTime.parse(str, formatter.withLocale(locale)),
                str -> LocalDateTime.parse(str, formatter.withLocale(locale)),
                str -> LocalDate.parse(str, formatter.withLocale(locale))
        );

        // Percorre a lista com Stream e tenta cada parser, retornando o primeiro que for bem-sucedido
        return parsers.stream()
                .map(parser -> {
                    try {
                        return parser.apply(dateStr);
                    } catch (DateTimeParseException e) {
                        return null; // Retorna null para continuar tentando com os proximos parsers
                    }
                })
                .filter(result -> result != null) // Filtra os resultados nao nulos
                .findFirst() // Retorna o primeiro resultado valido encontrado
                .orElse(null); // Retorna null se nenhum parser for bem-sucedido
    }

    /**
     * Obtem um `Temporal` correspondente a string de data fornecida.
     *
     * @param data A string da data.
     * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
     * @return O objeto de data correspondente.
     */
	public static Temporal getTemporal(String data, Locale... locale) {
		return (Temporal) identificarDatePattern(data, locale);
	}

    /**
     * Obtem e retorna um `LocalDate` a partir da string de data fornecida.
     *
     * @param data A string da data.
     * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
     * @return O objeto `LocalDate`.
     * @throws IllegalArgumentException Se o tipo de `Temporal` nao for suportado.
     */
	public static LocalDate setLocalDate(String data, Locale... locale) {
        Temporal temporal = getTemporal(data, locale);
        return Optional.ofNullable(TEMPORAL_TO_LOCALDATE.get(temporal.getClass()))
                .map(fn -> fn.apply(temporal))
                .orElseThrow(() -> new IllegalArgumentException("Unsupported Temporal type: " + temporal.getClass()));
    }
	
    /**
     * Obtem e retorna um `LocalDateTime` a partir da string de data fornecida.
     *
     * @param data A string da data.
     * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
     * @return O objeto `LocalDateTime`.
     * @throws IllegalArgumentException Se o tipo de `Temporal` nao for suportado.
     */
	public static LocalDateTime setLocalDateTime(String data, Locale... locale) {
        Temporal temporal = getTemporal(data, locale);
        return Optional.ofNullable(TEMPORAL_TO_LOCALDATETIME.get(temporal.getClass()))
                .map(fn -> fn.apply(temporal))
                .orElseThrow(() -> new IllegalArgumentException("Unsupported Temporal type: " + temporal.getClass()));
    }

    /**
     * Obtem e retorna um `Instant` a partir da string de data fornecida.
     *
     * @param data A string da data.
     * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
     * @return O objeto `Instant`.
     * @throws IllegalArgumentException Se o tipo de `Temporal` nao for suportado.
     */
	public static Instant setInstant(String data, Locale... locale) {
        Temporal temporal = getTemporal(data, locale);
        return Optional.ofNullable(TEMPORAL_TO_INSTANT.get(temporal.getClass()))
                       .map(fn -> fn.apply(temporal))
                       .orElseThrow(() -> new IllegalArgumentException("Unsupported Temporal type: " + temporal.getClass()));
    }
    
    /**
     * Obtem e retorna um `ZonedDateTime` a partir da string de data fornecida.
     *
     * @param data A string da data.
     * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
     * @return O objeto `ZonedDateTime`.
     * @throws IllegalArgumentException Se o tipo de `Temporal` nao for suportado.
     */
	public static ZonedDateTime setZonedDateTime(String data, Locale... locale) {
        Temporal temporal = getTemporal(data, locale);
        return Optional.ofNullable(TEMPORAL_TO_ZONEDDATETIME.get(temporal.getClass()))
                       .map(fn -> fn.apply(temporal))
                       .orElseThrow(() -> new IllegalArgumentException("Unsupported Temporal type: " + temporal.getClass()));
    }
    
    /**
     * Obtem e retorna um `OffsetDateTime` a partir da string de data fornecida.
     *
     * @param data A string da data.
     * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
     * @return O objeto `OffsetDateTime`.
     * @throws IllegalArgumentException Se o tipo de `Temporal` nao for suportado.
     */
	public static OffsetDateTime setOffsetDateTime(String data, Locale... locale) {
        Temporal temporal = getTemporal(data, locale);
        return Optional.ofNullable(TEMPORAL_TO_OFFSETDATETIME.get(temporal.getClass()))
                       .map(fn -> fn.apply(temporal))
                       .orElseThrow(() -> new IllegalArgumentException("Unsupported Temporal type: " + temporal.getClass()));
    }


    /**
     * Formata o `TemporalAccessor` correspondente a string de data fornecida para o formato desejado, ajustando o tipo se necessario.
     *
     * @param data A string da data.
     * @param pattern O padrao de formatacao.
     * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
     * @return O objeto de data ajustado.
     */
	protected static TemporalAccessor formatarTemporal(String data, String pattern, Locale... locale) {
		TemporalAccessor temporal = identificarDatePattern(data, currentLocale(locale));

		boolean requiresTime = pattern.contains("HH") || pattern.contains("mm") || pattern.contains("ss");
		boolean requiresZone = pattern.contains("Z") || pattern.contains("XXX") || pattern.contains("zzzz") || pattern.contains("z");

		if (temporal instanceof LocalDate) {
			if (requiresTime || requiresZone) {
				LocalDate localDate = (LocalDate) temporal;
				LocalDateTime localDateTime = localDate.atTime(LocalTime.now());
				ZonedDateTime zonedDateTime = localDateTime.atZone(ZoneId.of("America/Sao_Paulo"));
				return zonedDateTime;
			}
			return temporal;
		}

		if (temporal instanceof LocalDateTime) {
			if (requiresZone) {
				LocalDateTime localDateTime = (LocalDateTime) temporal;
				ZonedDateTime zonedDateTime = localDateTime.atZone(ZoneId.of("America/Sao_Paulo"));
				return zonedDateTime;
			}
			return temporal;
		}

		if (temporal instanceof ZonedDateTime || temporal instanceof OffsetDateTime) {
			return temporal;
		}

		return OffsetDateTime.now();
	}

    /**
     * Converte a data fornecida para um timestamp Unix (numero de segundos desde a epoca UNIX) e retorna como uma string.
     *
     * @param data A string da data.
     * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
     * @return O timestamp Unix.
     */
	public static String convertToUnixTimestamp(String data, Locale... locale) {
		return String.valueOf(setInstant(data, locale).getEpochSecond());
	}

	   /**
     * Formata a data fornecida usando o padrao de formatacao fornecido.
     *
     * @param data A string da data.
     * @param formato O padrao de formatacao.
     * @param locale O locale opcional para a formatacao. Se nao fornecido, sera utilizado o locale padrao do sistema.
     * @return A data formatada como string.
     */
	public static String formatarData(String data, String formato, Locale... locale) {
		return formatterDate(formatarTemporal(data, formato, locale), formato, locale);
	}


}