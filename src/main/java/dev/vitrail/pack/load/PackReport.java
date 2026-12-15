


package dev.vitrail.pack.load;

import dev.vitrail.pack.option.PackOption;
import dev.vitrail.pack.program.ProgramSet;
import dev.vitrail.pack.source.ShaderProperties;

import dev.vitrail.Vitrail;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public final class PackReport {

	private static final String PREFIX = "[pack] ";


	private static final int SAMPLE = 8;

	private PackReport() {
	}


	public static void log(LoadedPack pack) {
		Vitrail.logger().info("{}{}", PREFIX, PackStats.tsvHeader());
		Vitrail.logger().info("{}{}", PREFIX, pack.stats().tsvLine(pack.packName()));
		detail(pack);
	}


	public static void couldNotRead(String name, Exception cause) {
		Vitrail.logger().warn("{}{} could not be read, so there is no report of it", PREFIX, name,
				cause);
	}

	private static void detail(LoadedPack pack) {
		PackStats stats = pack.stats();
		ProgramSet programs = pack.programs();

		Vitrail.logger().info("{}{}: {} in {} ms, {} files{}", PREFIX, pack.packName(),
				pack.fromZip() ? "zip" : "directory", pack.loadMillis(), stats.files(),
				pack.caseInsensitiveHits() == 0 ? "" : ", " + pack.caseInsensitiveHits() + " resolved ignoring case");

		Vitrail.logger().info("{}  files by extension {}", PREFIX, stats.filesByExtension());


		Vitrail.logger().info("{}  stage files {}, shared bodies {}", PREFIX,
				stats.stageFiles(), stats.includeFiles());

		Vitrail.logger().info("{}  programs recognised {} across {}, by stage {}, {} distinct names", PREFIX,
				programs.count(), programs.countByDimension(), programs.countByStage(), programs.distinctNames());

		Vitrail.logger().info("{}  options {}: toggle {}, value {}, const {}, commented out {}, with a value list {}",
				PREFIX, pack.options().count(),
				pack.options().countByKind(PackOption.Kind.TOGGLE),
				pack.options().countByKind(PackOption.Kind.VALUE),
				pack.options().countByKind(PackOption.Kind.CONST),
				pack.options().disabledCount(), pack.options().withValueListCount());

		Vitrail.logger().info("{}  dimensions {}{}", PREFIX, pack.dimensions().names(),
				pack.dimensions().hasDimensionProperties() ? ", declared in dimension.properties" : "");

		ShaderProperties properties = pack.properties();
		if (properties.present()) {
			Vitrail.logger().info(
					"{}  shaders.properties: {} directives, {} continuations, {} profiles, {} custom uniforms, "
							+ "{} screen tokens, {} sliders, {} blend directives, {} programs switched off",
					PREFIX, properties.directiveCount(), properties.continuationCount(),
					properties.profiles().size(), properties.customUniformTypes().size(),
					properties.screenTokens().size(), properties.sliders().size(),
					properties.blendCount(), pack.disabledPrograms().size());

			logIfAny("  keys not read", properties.ignoredPrefixes());
		} else {
			Vitrail.logger().info("{}  no shaders.properties", PREFIX);
		}

		List<String> places = new ArrayList<>();
		places.add(ProgramSet.ROOT);
		places.addAll(pack.dimensions().names());

		for (String place : places) {


			if (pack.resolved().resolutions(place).isEmpty()) {
				continue;
			}

			Vitrail.logger().info("{}  {}: {} programs served directly, {} through a fallback, {} not served",
					PREFIX, place.isEmpty() ? "(root)" : place,
					pack.resolved().directCount(place), pack.resolved().inheritedCount(place),
					pack.resolved().unservedCount(place));
		}

		Vitrail.logger().info("{}  expansion of {} units: {}", PREFIX, pack.expandedUnits(), pack.expansion());
		if (!pack.expansion().clean()) {
			Vitrail.logger().warn("{}  expansion did not come out clean, see the counters above", PREFIX);
		}


		pack.looseDirectives().forEach(loose -> Vitrail.logger().warn(
				"{}  directive read as the reference reads it: {}", PREFIX, loose));

		logIfAny("  ignored directories", programs.skippedDirectories());
		logIfAny("  unrecognised program names", programs.skippedNames());

		if (!pack.options().caseCollisions().isEmpty()) {
			Vitrail.logger().warn("{}  settings differing only by case: {}", PREFIX,
					pack.options().caseCollisions());
		}
	}

	private static void logIfAny(String label, Map<String, Integer> counts) {
		if (counts.isEmpty()) {
			return;
		}

		String sample = counts.entrySet().stream()
				.limit(SAMPLE)
				.map(entry -> entry.getKey() + " x" + entry.getValue())
				.reduce((a, b) -> a + ", " + b)
				.orElse("");

		Vitrail.logger().info("{}{} {}: {}{}", PREFIX, label, counts.size(), sample,
				counts.size() > SAMPLE ? ", ..." : "");
	}
}
