package com.finnomo.mw.enums;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum LanguagesEnum {
	ar,hi,en;
	public static List<String> getAvalaibleLanguages() {
		return Stream.of(LanguagesEnum.values())
                .map(Enum::name)
                .collect(Collectors.toList());
	}
}