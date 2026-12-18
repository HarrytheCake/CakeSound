package io.github.harrythecake.cakesound;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Small JSON files: lenient reads (comments allowed), pretty writes through a temp file. */
public final class JsonFiles {
	public static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

	private JsonFiles() {
	}

	/**
	 * The file as {@code type}, or null when it's missing or broken. A broken file is logged and copied to
	 * {@code <name>.broken}: the next save writes the defaults over it.
	 */
	public static <T> T read(Path file, Class<T> type) {
		if (!Files.isRegularFile(file)) {
			return null;
		}
		try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
			return parse(reader, type);
		} catch (Exception e) {
			Path copy = file.resolveSibling(file.getFileName() + ".broken");
			try {
				Files.copy(file, copy, StandardCopyOption.REPLACE_EXISTING);
				CakeSoundMod.LOG.warn("CakeSound: could not read {} ({}); using defaults (copy kept at {})", file, e.toString(), copy);
			} catch (IOException copyFailed) {
				CakeSoundMod.LOG.warn("CakeSound: could not read {} ({}); using defaults (could not keep a copy at {}: {})",
						file, e.toString(), copy, copyFailed.toString());
			}
			return null;
		}
	}

	public static <T> T parse(String text, Class<T> type) {
		return parse(new StringReader(text), type);
	}

	private static <T> T parse(Reader reader, Class<T> type) {
		JsonReader json = new JsonReader(reader);
		json.setLenient(true);
		return GSON.fromJson(json, type);
	}

	public static void write(Path file, Object value) throws IOException {
		writeText(file, GSON.toJson(value) + "\n");
	}

	public static void writeText(Path file, String text) throws IOException {
		Files.createDirectories(file.getParent());
		Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
		Files.writeString(tmp, text, StandardCharsets.UTF_8);
		Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
	}
}
