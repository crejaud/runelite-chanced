package com.crejaud.chanced;

import static org.junit.Assert.assertEquals;
import java.time.LocalDateTime;
import org.junit.Test;

public class DebugReportsTest
{
	private static final LocalDateTime TIME = LocalDateTime.of(2026, 12, 5, 14, 32, 7);

	@Test
	public void fileNameStartsWithTheTimeAndNamesTheSource()
	{
		// GIVEN an alert from the Corrupted Hunllef
		String source = "Corrupted Hunllef";

		// WHEN naming its report
		String name = DebugReports.fileName(TIME, source);

		// THEN the name sorts by time and says which alert it is
		assertEquals("2026-12-05_14-32-07-corrupted-hunllef.json", name);
	}

	@Test
	public void fileNameDropsCharactersFileSystemsReject()
	{
		// GIVEN a source whose name has punctuation
		String source = "K'ril Tsutsaroth (lvl 650)";

		// WHEN naming its report
		String name = DebugReports.fileName(TIME, source);

		// THEN only letters, digits and dashes remain after the time
		assertEquals("2026-12-05_14-32-07-k-ril-tsutsaroth-lvl-650.json", name);
	}
}
