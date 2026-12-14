package org.qortium.api.resource;

import org.junit.Before;
import org.junit.Test;
import org.qortium.arbitrary.ArbitraryDataFile.ResourceIdType;
import org.qortium.arbitrary.ArbitraryDataReader;
import org.qortium.arbitrary.exception.MissingDataException;
import org.qortium.arbitrary.misc.Service;
import org.qortium.repository.DataException;
import org.qortium.test.common.Common;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class ArbitraryDownloadWaitTests extends Common {
	private Reader reader;

	@Before
	public void setupReader() throws Exception {
		Common.useDefaultSettings();
		reader = new Reader();
	}

	// No network, filesystem loads, or background builds.
	private static final class Reader extends ArbitraryDataReader {
		final CountDownLatch polled = new CountDownLatch(1);
		int queuedPolls, polls, cacheChecks, missing, loads;
		boolean cached, rebuilt;

		Reader() throws DataException {
			super("test", ResourceIdType.NAME, Service.WEBSITE, null);
		}

		@Override public boolean isBuilding() {
			polled.countDown();
			return polls++ < queuedPolls;
		}

		@Override public boolean isCachedDataAvailable() {
			cacheChecks++;
			return cached;
		}

		@Override public void loadSynchronously(boolean rebuild) throws MissingDataException {
			rebuilt = rebuild;
			if (++loads <= missing)
				throw new MissingDataException("missing chunks");
		}
	}

	@Test
	public void queuedBuildDoesNotSpin() throws Exception {
		reader.queuedPolls = Integer.MAX_VALUE;
		try {
			ArbitraryResource.loadWithRetries(reader, false, 5, 50);
			fail("Queued request should time out");
		} catch (DataException e) {
			assertTrue(e.getMessage().contains("Timed out"));
		}
		assertTrue(reader.polls <= 2);
		assertEquals(0, reader.loads);
	}

	@Test
	public void queuedBuildCanFinishDuringCacheCheck() throws Exception {
		reader.queuedPolls = 1;
		reader.cached = true;
		ArbitraryResource.loadWithRetries(reader, false, 5, 5000);
		assertEquals(1, reader.cacheChecks);
		assertEquals(0, reader.loads);
	}

	@Test
	public void forcedRebuildWaitsAndIgnoresTheCache() throws Exception {
		reader.queuedPolls = 1;
		reader.cached = true;
		ArbitraryResource.loadWithRetries(reader, true, 0, 5000);
		assertEquals(0, reader.cacheChecks);
		assertEquals(1, reader.loads);
		assertTrue(reader.rebuilt);
	}

	@Test
	public void missingDataExhaustsActualRetries() throws Exception {
		reader.missing = 4;
		try {
			ArbitraryResource.loadWithRetries(reader, false, 2, 5000);
			fail("Expected missing data");
		} catch (MissingDataException e) {
			assertEquals("missing chunks", e.getMessage());
		}
		assertEquals(3, reader.loads);
	}

	@Test
	public void waitingLeavesRetryBudgetIntact() throws Exception {
		reader.queuedPolls = 1;
		reader.missing = 1;
		ArbitraryResource.loadWithRetries(reader, false, 1, 5000);
		assertEquals(2, reader.loads);
	}

	@Test
	public void interruptionReleasesAWaitingRequest() throws Exception {
		reader.queuedPolls = Integer.MAX_VALUE;
		AtomicReference<Throwable> result = new AtomicReference<>();
		Thread request = new Thread(() -> {
			try {
				ArbitraryResource.loadWithRetries(reader, false, 5, 60_000);
			} catch (Throwable failure) {
				result.set(failure);
			}
		});
		request.start();
		try {
			assertTrue(reader.polled.await(5, TimeUnit.SECONDS));
			request.interrupt();
			request.join(5000);
			assertFalse(request.isAlive());
			assertTrue(result.get() instanceof InterruptedException);
		} finally {
			request.interrupt();
			request.join(5000);
		}
	}
}
