/**
 *
 */
package net.sf.wubiq.utils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * Installs a file into a directory only an administrator can write, through the administrator prompt of macOS.
 * @author Federico Alcantara
 *
 */
public enum AdministratorInstall {
	INSTANCE;

	private static final Log LOG = LogFactory.getLog(AdministratorInstall.class);
	private static final String SCRIPT = "do shell script \"/bin/mkdir -p \" & quoted form of (item 1 of argv)"
			+ " & \" && /usr/bin/install -m 644 -o root -g wheel \" & quoted form of (item 2 of argv)"
			+ " & \" \" & quoted form of (item 3 of argv)"
			+ " with prompt (item 4 of argv) with administrator privileges";

	/**
	 * Tells whether the target file can only be written through the administrator prompt.
	 * @param target File to write.
	 * @return True on a packaged macOS client whose target directory this user cannot write.
	 */
	public boolean isNeeded(File target) {
		return System.getProperty("os.name").startsWith("Mac")
				&& InstallerUtils.INSTANCE.isPackaged()
				&& !Files.isWritable(target.getParentFile().toPath());
	}

	/**
	 * Copies the source file to the target as root, after macOS asks for an administrator.
	 * @param source File to copy.
	 * @param target File to create or replace; its directory is created when it does not exist.
	 * @param prompt Text the administrator prompt shows.
	 * @return True when the file was installed; false when the request was cancelled or refused.
	 * @throws IOException When osascript cannot be started or read.
	 * @throws InterruptedException When the wait is interrupted.
	 */
	public boolean install(File source, File target, String prompt) throws IOException, InterruptedException {
		ProcessBuilder processBuilder = new ProcessBuilder("/usr/bin/osascript",
				"-e", "on run argv", "-e", SCRIPT, "-e", "end run",
				target.getParentFile().getAbsolutePath(), source.getAbsolutePath(), target.getAbsolutePath(), prompt);
		processBuilder.redirectErrorStream(true);
		Process process = processBuilder.start();
		String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
		int exitCode = process.waitFor();
		if (exitCode != 0) {
			LOG.error("The administrator install ended with " + exitCode + ": " + output.trim());
		}
		return exitCode == 0;
	}
}
