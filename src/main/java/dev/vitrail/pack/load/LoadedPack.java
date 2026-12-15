


package dev.vitrail.pack.load;

import dev.vitrail.pack.option.OptionIndex;
import dev.vitrail.pack.program.ProgramResolver;
import dev.vitrail.pack.program.ProgramSet;
import dev.vitrail.pack.source.DimensionSet;
import dev.vitrail.pack.source.ExpansionStats;
import dev.vitrail.pack.source.ShaderProperties;

import java.util.List;
import java.util.Set;


public record LoadedPack(String packName, boolean fromZip, DimensionSet dimensions,
		ShaderProperties properties, OptionIndex options, ProgramSet programs,
		ProgramResolver resolved, PackStats stats, ExpansionStats expansion, int expandedUnits,
		List<String> looseDirectives, Set<String> disabledPrograms, int caseInsensitiveHits,
		long loadMillis) {
}
