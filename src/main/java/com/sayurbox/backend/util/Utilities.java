package com.sayurbox.backend.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.sayurbox.backend.enums.UserRole;
import com.sayurbox.backend.response.GenericResponse;
import com.sayurbox.backend.response.SearchResponse;
import com.sayurbox.backend.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.*;
import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

import static com.sayurbox.backend.util.Constants.WIB;

@Service
@Validated
@Slf4j
public class Utilities {
	private static final Logger LOGGER = LoggerFactory.getLogger(Utilities.class);
	private static final String ALPHA_NUMERIC_STRING = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789abcdefghijklmnopqrstuvxyz";
	private static final String START_DATE_FORMAT = "yyyy/MM/dd 00:00:00";
	private static final String END_DATE_FORMAT = "yyyy/MM/dd 23:59:59";
	private static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

	@Autowired
	private RedisService redisService;

	public static void printDateTime(String message, DateTimeFormatter dateTimeFormatter) {
		var zdt = ZonedDateTime.now(ZoneId.systemDefault());
		if (!LOGGER.isDebugEnabled()) {
			LOGGER.info("PrintDate : {}", message + dateTimeFormatter.format(zdt));
		}
	}

	public static Date convertStringToDate(String dateString){
		try{
			return new SimpleDateFormat(DATE_FORMAT).parse(dateString);
		}catch (ParseException e) {
			LOGGER.error("Error converting multipartFile to file", e);
			return null;
		}
	}

	public static String convertDateToString(Date date){
		if(Utilities.isNotBlank(date)) {
			return new SimpleDateFormat(DATE_FORMAT).format(date);
		}else
			return null;
	}

	public static Date getCurrentDateTime() {
		return Date.from(ZonedDateTime.now(ZoneId.systemDefault()).toInstant());
	}

	public static LocalDate getLocalDateFromDateString(@NotBlank final String date, @NotBlank final String format) {
		return LocalDate.parse(date, DateTimeFormatter.ofPattern(format));
	}

	public static boolean isValidEmail(String email) {
		var pattern = Pattern.compile(Constants.EMAIL_PATTERN);
		var matcher = pattern.matcher(email);
		return matcher.matches();
	}

	public static Date yesterday() {
		var cal = Calendar.getInstance(TimeZone.getTimeZone(ZoneId.systemDefault()));
		cal.add(Calendar.DATE, -1);
		return cal.getTime();
	}

	public static Date getStartOfDay(Date date) {
		var cal = Calendar.getInstance(TimeZone.getTimeZone(ZoneId.systemDefault()));
		cal.setTime(date);
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		return cal.getTime();
	}

	public static Date getTodayDate() {
		return getTodayAt(0, 0);
	}

	public static Date getTodayAt(Integer hour) {
		return getTodayAt(hour, 0);
	}

	public static Date getTodayAt(Integer hour, Integer minute) {
		var cal = Calendar.getInstance(TimeZone.getTimeZone(ZoneId.systemDefault()));
		cal.set(Calendar.HOUR_OF_DAY, hour);
		cal.set(Calendar.MINUTE, minute);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		return cal.getTime();
	}

	public static Date getTomorrowDate() {
		return getTomorrowAt(0, 0);
	}

	public static Date getTomorrowAt(Integer hour) {
		return getTomorrowAt(hour, 0);
	}

	public static Date getTomorrowAt(Integer hour, Integer minute) {
		var cal = Calendar.getInstance(TimeZone.getTimeZone(ZoneId.systemDefault()));
		cal.add(Calendar.DATE, 1);
		cal.set(Calendar.HOUR_OF_DAY, hour);
		cal.set(Calendar.MINUTE, minute);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		return cal.getTime();
	}

	public static String getYesterdayStartDateString() {
		return new SimpleDateFormat(START_DATE_FORMAT).format(yesterday());
	}
	
	public static String getTodayEndDateString() {
		return new SimpleDateFormat(END_DATE_FORMAT).format(getCurrentDateTime());
	}
	
	public static Long getYesterdayStartUnixTime() {
		return new Date(getYesterdayStartDateString()).getTime();
	}
	
	public static Long getTodayEndUnixTime() {
		return new Date(getTodayEndDateString()).getTime();
	}
	
	public static Long getStartUnixTime(int days) {
		var cal = Calendar.getInstance(TimeZone.getTimeZone(ZoneId.systemDefault()));
		cal.add(Calendar.DATE, days);
		return new Date(new SimpleDateFormat(START_DATE_FORMAT).format(cal.getTime())).getTime();
	}
	
	public static Long getEndUnixTime(int days) {
		var cal = Calendar.getInstance(TimeZone.getTimeZone(ZoneId.systemDefault()));
		cal.add(Calendar.DATE, days);
		return new Date(new SimpleDateFormat(END_DATE_FORMAT).format(cal.getTime())).getTime();
	}

	public static Date makeDate(Integer year, Integer month, Integer date) {
		var calendar = Calendar.getInstance(TimeZone.getTimeZone(ZoneId.systemDefault()));
		calendar.set(year, month - 1, date, 0, 0 ,0);
		calendar.set(Calendar.MILLISECOND, 0);

		return calendar.getTime();
	}

	public static LocalDate convertEpochMilliToLocalDate(@NotNull Long epochMilli) {
		return convertEpochMilliToLocalDateTime(epochMilli).toLocalDate();
	}

	public static LocalDateTime convertEpochMilliToLocalDateTime(@NotNull Long epochMilli) {
		return LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneId.of(WIB));
	}

	public static Date convertEpochMilliToDate(@NotNull Long epoch, @NotBlank String formatString) {
		var format = new SimpleDateFormat(formatString);
		format.setTimeZone(TimeZone.getTimeZone(WIB));
		return new Date(format.format(new Date(epoch)));
	}

	public static File convertMultiPartFileToFile(MultipartFile file) {
		var convertedFile = new File(file.getOriginalFilename());
		try (var fos = new FileOutputStream(convertedFile)) {
			fos.write(file.getBytes());
		} catch (IOException e) {
			LOGGER.error("Error converting multipartFile to file", e);
		}
		return convertedFile;
	}
	
	public static GenericResponse errorResponse(Exception e, HttpServletResponse response, Logger logger) {
		logger.error("Error: ", e);
		response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
		return new GenericResponse(false, e.getMessage());
	}

	public static String formatDouble(double d) {
		if (d == (long) d)
			return String.format("%d", (long) d);
		else
			return String.format("%s", d);
	}

	public static String exceptionFormatter(Exception e) {
		var sb = new StringBuilder(" | Exception : " + e.getClass());
		if (e.getCause() != null) {
			sb.append(" | Cause : " + e.getCause());
		}
		if (e.getMessage() != null) {
			sb.append(" | Exception message : " + e.getMessage().replaceAll("\"", ""));
		}
		if (e.getStackTrace() != null) {
			sb.append(" | StackTrace : " + StringUtils.join(
					Arrays.asList(e.getStackTrace()).subList(0, Math.min(e.getStackTrace().length, 15)),
					"____"));
		}
		return sb.toString();
	}

	public static <T> List<T> reduceListAsPerLimit(List<T> objects, SearchResponse response, Integer iLimit, Integer iPage) {
		Integer limit = iLimit == null ? objects.size() : iLimit;
		Integer reqPage = iPage == null ? 0 : iPage;
		Integer totalCount = objects.size();
		Integer totalPages = (int) Math.ceil((double)totalCount/limit);
		if(reqPage < totalPages) {
			objects = objects.subList(reqPage * limit, ((reqPage+1) * limit) > totalCount ? totalCount : ((reqPage+1) * limit));
		}
		response.setTotalPages(totalPages);
		response.setCurrentPage(reqPage);
		response.setTotalDataCount(totalCount);
		response.setCurrentDataCount(objects.size());
		return objects;
	}

	public static BigDecimal getQuantityInKg(String givenUom, String skuUom, BigDecimal converterQuan, BigDecimal converter, BigDecimal quantity) {
		if(givenUom.equals(skuUom)) {
			return 	quantity;
		} else {
			return (quantity.divide(converterQuan,2, RoundingMode.HALF_UP)).multiply(converter);
		}
	}
	
	public static String generateRandomString(int size) {
		var builder = new StringBuilder();
		while (size-- != 0) {
			int character = (int) (Math.random() * ALPHA_NUMERIC_STRING.length());
			builder.append(ALPHA_NUMERIC_STRING.charAt(character));
		}
		return builder.toString();
	}
	
	public static boolean isValidRole(String role) {
	    for (UserRole c : UserRole.values()) {
	        if (c.name().equals(role)) {
	            return true;
	        }
	    }
	    log.info("Not a valid user role:{}", role);
	    return false;
	}

	public static boolean isBlank(Object value) {
		if (value == null) {
			return true;
		} else if (value instanceof String) {
			return (((String) value).trim().length() == 0);
		} else if (value instanceof Map) {
			return ((Map) value).isEmpty();
		} else if (value instanceof Collection) {
			return ((Collection) value).isEmpty();
		} else {
			return value.getClass().isArray() && (Array.getLength(value) == 0);
		}
	}

	public static boolean isNotBlank(Object value) {
		return !isBlank(value);
	}

	public static String objToJsonString(Object obj, boolean indentation, boolean includeNulls, DateFormat dateFormat) {
		try {
			if (obj != null) {
				var om = new ObjectMapper();
				if (!includeNulls) {
					om.setSerializationInclusion(JsonInclude.Include.NON_EMPTY);
				}
				if (indentation) {
					om.configure(SerializationFeature.INDENT_OUTPUT, true);
				}
				om.setDateFormat(dateFormat);
				return om.writeValueAsString(obj);
			} else
				return null;
		} catch (Exception e) {
			log.error("Error in objToJsonString", e);
			return null;
		}
	}

	public static String objToJsonString(Object obj) {
		return objToJsonString(obj, true, false, new SimpleDateFormat(DATE_FORMAT));
	}

	public static int calculateAgeInMonthsBetweenTwoDates(LocalDate startDate, LocalDate endDate) {
		Period p = Period.between(startDate, endDate);

		return p.getMonths();
		
	}
}
