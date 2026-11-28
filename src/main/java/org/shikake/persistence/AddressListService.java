package org.shikake.persistence;

import org.shikake.datatype.Float32ValueType;
import org.shikake.datatype.Int32ValueType;
import org.shikake.datatype.ValueType;
import org.shikake.domain.ProcessInfo;
import org.shikake.domain.SavedAddress;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;

public final class AddressListService {
    public static final String FILE_EXTENSION = "shikake";
    private static final String FORMAT_VERSION = "1";
    private static final int MAX_ADDRESS_COUNT = 100_000;

    public void save(Path path, ProcessInfo process, List<SavedAddress> addresses) throws IOException {
        Properties properties = new Properties();
        properties.setProperty("version", FORMAT_VERSION);
        properties.setProperty("process.name", process.name());
        properties.setProperty("address.count", Integer.toString(addresses.size()));

        for (int index = 0; index < addresses.size(); index++) {
            SavedAddress address = addresses.get(index);
            String prefix = "address." + index + ".";
            properties.setProperty(prefix + "description", address.description());
            properties.setProperty(prefix + "value", Long.toUnsignedString(address.address(), 16));
            properties.setProperty(prefix + "type", address.valueType().id());
        }

        try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            properties.store(writer, "Shikake address list");
        }
    }

    public AddressListDocument load(Path path) throws IOException {
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }

        if (!FORMAT_VERSION.equals(require(properties, "version"))) {
            throw new IOException("Versi file address list tidak didukung.");
        }

        int count = parseCount(require(properties, "address.count"));
        String processName = require(properties, "process.name");
        List<SavedAddress> addresses = new ArrayList<>(count);
        Set<Long> uniqueAddresses = new HashSet<>();

        for (int index = 0; index < count; index++) {
            String prefix = "address." + index + ".";
            String description = require(properties, prefix + "description");
            long address = parseAddress(require(properties, prefix + "value"));
            ValueType valueType = parseType(require(properties, prefix + "type"));
            if (!uniqueAddresses.add(address)) {
                throw new IOException("File memuat address duplikat: " + Long.toUnsignedString(address, 16));
            }
            addresses.add(new SavedAddress(description, address, valueType));
        }
        return new AddressListDocument(processName, List.copyOf(addresses));
    }

    private static String require(Properties properties, String key) throws IOException {
        String value = properties.getProperty(key);
        if (value == null) {
            throw new IOException("File address list tidak lengkap: " + key);
        }
        return value;
    }

    private static int parseCount(String value) throws IOException {
        try {
            int count = Integer.parseInt(value);
            if (count < 0 || count > MAX_ADDRESS_COUNT) {
                throw new NumberFormatException();
            }
            return count;
        } catch (NumberFormatException exception) {
            throw new IOException("Jumlah address pada file tidak valid.", exception);
        }
    }

    private static long parseAddress(String value) throws IOException {
        try {
            return Long.parseUnsignedLong(value, 16);
        } catch (NumberFormatException exception) {
            throw new IOException("Format address pada file tidak valid.", exception);
        }
    }

    private static ValueType parseType(String id) throws IOException {
        return switch (id) {
            case "int32" -> new Int32ValueType();
            case "float32" -> new Float32ValueType();
            default -> throw new IOException("Tipe data pada file tidak didukung: " + id);
        };
    }

    public record AddressListDocument(String sourceProcessName, List<SavedAddress> addresses) {
    }
}
