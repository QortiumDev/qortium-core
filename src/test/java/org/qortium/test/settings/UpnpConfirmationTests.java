package org.qortium.test.settings;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.qortium.MergeSettings;
import org.qortium.settings.Settings;
import org.qortium.settings.UpnpReview;
import org.qortium.test.common.Common;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.Assert.*;

public class UpnpConfirmationTests extends Common {
	private static final ObjectMapper JSON = new ObjectMapper();
	private static final String RECORD = "uPnPConfirmedFor";

	@Rule public final TemporaryFolder folder = new TemporaryFolder();

	@After
	public void restore() throws Exception {
		Common.useDefaultSettings();
	}

	private Path load(String json) throws Exception {
		Path file = folder.newFile().toPath();
		Files.writeString(file, json);
		Settings.fileInstance(file.toString());
		return file;
	}

	private String decision(String action) throws Exception {
		UpnpReview review = Settings.reviewPortMapping();
		return JSON.writeValueAsString(Map.of("reviewId", review.reviewId, "decision", action,
				"peerPort", review.peerPort, "dataPort", review.dataPort));
	}

	private static void rejected(String request) throws Exception {
		try {
			Settings.decidePortMapping(request);
			fail("Accepted invalid or stale review");
		} catch (IllegalArgumentException expected) {
			assertFalse(Settings.getInstance().shouldMapPorts());
		}
	}

	@Test
	public void preferenceNeverConfirmsAndRevocationSurvivesRestart() throws Exception {
		for (String initial : new String[] { "{}", "{\"uPnPEnabled\":true}", "{\"uPnPEnabled\":false}" }) {
			Path file = load(initial);
			assertFalse(Settings.getInstance().shouldMapPorts());
			Settings.updateAndSave("{\"uPnPEnabled\":true}");
			assertFalse(Settings.getInstance().shouldMapPorts());
			Settings.decidePortMapping(decision("confirm"));
			assertTrue(Settings.reviewPortMapping().restartRequired);
			Settings.updateAndSave("{\"storagePolicy\":\"FOLLOWED\"}");
			Settings.fileInstance(file.toString());
			assertTrue(Settings.getInstance().shouldMapPorts());
			assertFalse(Settings.reviewPortMapping().restartRequired);
			assertFalse(Settings.getMetadata().writable.containsKey(RECORD));
			for (String off : new String[] {"false", "null", "disable"}) {
				if ("disable".equals(off)) Settings.decidePortMapping(decision(off));
				else Settings.updateAndSave("{\"uPnPEnabled\":" + off + "}");
				assertFalse(JSON.readTree(file.toFile()).has(RECORD));
				assertFalse(Settings.getInstance().shouldMapPorts());
				Settings.updateAndSave("{\"uPnPEnabled\":true}");
				Settings.fileInstance(file.toString());
				assertFalse(Settings.getInstance().shouldMapPorts());
				assertEquals("FOLLOWED", JSON.readTree(file.toFile()).get("storagePolicy").asText());
				Settings.decidePortMapping(decision("confirm"));
			}
		}
	}

	@Test
	public void reviewBindsRevisionProfileAndActualPorts() throws Exception {
		Path file = load("{\"listenPort\":33771,\"listenDataPort\":33772}");
		String request = decision("confirm");
		rejected(request.replace("33772", "33773"));
		rejected(decision("yes"));
		rejected("{}");
		Settings.fileInstance(file.toString());
		rejected(request);
		String changed = decision("confirm");
		Files.writeString(file, "{\"listenPort\":33774,\"listenDataPort\":33772}");
		rejected(changed);
		Settings.fileInstance(file.toString());
		Settings.decidePortMapping(decision("confirm"));
		assertTrue(Settings.getInstance().shouldMapPorts());
		Path copied = load(Files.readString(file));
		assertFalse(Settings.getInstance().shouldMapPorts());
		Settings.fileInstance(file.toString());
		Settings.updateAndSave("{\"listenPort\":33775}");
		assertFalse(Settings.getInstance().shouldMapPorts());
		Settings.updateAndSave("{\"listenPort\":33774}");
		assertFalse(Settings.getInstance().shouldMapPorts());
		assertFalse(Files.isSameFile(file, copied));
	}

	@Test
	public void manualDisableRetiresGrantOnDirectLaunch() throws Exception {
		Path file = load("{}");
		Settings.decidePortMapping(decision("confirm"));
		var raw = (com.fasterxml.jackson.databind.node.ObjectNode) JSON.readTree(file.toFile());
		raw.put("uPnPEnabled", false);
		JSON.writeValue(file.toFile(), raw);
		Settings.fileInstance(file.toString());
		assertFalse(JSON.readTree(file.toFile()).has(RECORD));
		assertFalse(Settings.getInstance().shouldMapPorts());
		try {
			Settings.updateAndSave("{\"uPnPConfirmedFor\":\"manual\"}");
			fail("Ordinary settings patch must not grant consent");
		} catch (IllegalArgumentException expected) {
			assertFalse(Settings.getInstance().shouldMapPorts());
		}
	}

	@Test
	public void onlyDirectIpCanMap() throws Exception {
		load("{\"allowedTransports\":[\"I2P\"]}");
		rejected(decision("confirm"));
		Settings.updateAndSave("{\"allowedTransports\":[\"IP\"]}");
		assertFalse(Settings.getInstance().shouldMapPorts());
		Settings.decidePortMapping(decision("confirm"));
		assertTrue(Settings.getInstance().shouldMapPorts());
		Settings.updateAndSave("{\"allowedTransports\":[\"I2P\"]}");
		assertFalse(Settings.getInstance().shouldMapPorts());
		Settings.updateAndSave("{\"allowedTransports\":[\"IP\",\"I2P\"]}");
		assertTrue(Settings.getInstance().shouldMapPorts());
	}

	@Test
	public void templateAndSnapshotCannotGrantAndLocalChoiceSurvivesDefaultChange() throws Exception {
		Path file = load("{\"uPnPEnabled\":false}");
		Path template = folder.newFile().toPath();
		Path snapshot = folder.newFile().toPath();
		Settings.decidePortMapping(decision("confirm"));
		String granted = Files.readString(file);
		Files.writeString(template, granted);
		Files.writeString(snapshot, granted);
		MergeSettings.merge(template, snapshot, file);
		Settings.fileInstance(file.toString());
		assertTrue(Settings.getInstance().shouldMapPorts());
		assertFalse(JSON.readTree(snapshot.toFile()).has(RECORD));
		Files.delete(file);
		MergeSettings.merge(template, snapshot, file);
		Settings.fileInstance(file.toString());
		assertFalse(Settings.getInstance().shouldMapPorts());
		assertFalse(JSON.readTree(file.toFile()).has(RECORD));
		for (boolean local : new boolean[] {true, false}) {
			String old = "{\"uPnPEnabled\":" + local + "}";
			Files.writeString(file, old);
			Files.writeString(snapshot, old);
			Files.writeString(template, "{\"uPnPEnabled\":" + !local + "}");
			MergeSettings.merge(template, snapshot, file);
			Settings.fileInstance(file.toString());
			assertEquals(local, Settings.getInstance().isUPnPEnabled());
			assertFalse(Settings.getInstance().shouldMapPorts());
		}
		Files.writeString(file, granted);
		Settings.fileInstance(file.toString());
		Settings.updateAndSave("{\"uPnPEnabled\":null}");
		MergeSettings.merge(template, snapshot, file);
		Settings.fileInstance(file.toString());
		assertFalse(Settings.getInstance().shouldMapPorts());
	}
}
