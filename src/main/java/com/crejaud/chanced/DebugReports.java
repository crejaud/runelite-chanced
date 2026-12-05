package com.crejaud.chanced;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.runelite.client.util.Filepath;

/**
 * Debug reports saved on the player's computer, one file per alert, in the plugin folder's
 * {@value #FOLDER} folder. Nothing here sends them anywhere: the player shares one by hand.
 */
final class DebugReports
{
	static final String FOLDER = "reports";
	static final String EXTENSION = ".json";
	/** The oldest reports past this many are deleted, so the folder stays small. */
	static final int KEEP = 200;
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

	private DebugReports()
	{
	}

	/** For example {@code 2026-12-05_14-32-07-corrupted-hunllef.json}: sorts by time, says which alert. */
	static String fileName(LocalDateTime time, String source)
	{
		String slug = source == null ? "" : source.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-")
			.replaceAll("^-|-$", "");
		return TIME.format(time) + (slug.isEmpty() ? "" : "-" + slug) + EXTENSION;
	}

	/** Writes the report and deletes all but the newest {@value #KEEP}. Blocking disk IO. */
	static void save(Filepath pluginDir, String name, String report) throws IOException
	{
		Filepath dir = folder(pluginDir);
		dir.joinSegment(name).write(report);
		List<Filepath> all = list(dir);
		for (int i = 0; i < all.size() - KEEP; i++)
		{
			all.get(i).deleteIfExists();
		}
	}

	/** The newest report, or null when there is none. Blocking disk IO. */
	static Filepath latest(Filepath pluginDir) throws IOException
	{
		List<Filepath> all = list(folder(pluginDir));
		return all.isEmpty() ? null : all.get(all.size() - 1);
	}

	static Filepath folder(Filepath pluginDir) throws IOException
	{
		Filepath dir = pluginDir.joinSegment(FOLDER);
		dir.createDirectories();
		return dir;
	}

	/** Reports oldest first: the names start with the time. */
	private static List<Filepath> list(Filepath dir) throws IOException
	{
		try (Stream<Filepath> files = dir.walk(1))
		{
			return files.filter(f -> f.isFile() && f.getFileName().endsWith(EXTENSION))
				.sorted(Comparator.comparing(Filepath::getFileName))
				.collect(Collectors.toList());
		}
	}
}
