package org.qortium.repository.hsqldb;

import org.junit.Before;
import org.junit.Test;
import org.qortium.api.resource.GroupsResource;
import org.qortium.data.group.GroupData;
import org.qortium.data.group.GroupInviteData;
import org.qortium.group.Group.ApprovalThreshold;
import org.qortium.repository.DataException;
import org.qortium.repository.GroupRepository;
import org.qortium.repository.Repository;
import org.qortium.repository.RepositoryManager;
import org.qortium.test.common.Common;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class GroupInviteListTests extends Common {

	private static final long EXPIRY = 1_600_000_000_000L;

	@Before
	public void seedInvites() throws DataException {
		Common.useDefaultSettings();
		try (Repository repository = RepositoryManager.getRepository()) {
			GroupRepository groups = repository.getGroupRepository();
			// Group 103 and invitee C see the same sequence with expired rows at both ends.
			Long[] expiries = { EXPIRY - 2, null, EXPIRY, Long.MAX_VALUE, EXPIRY - 2 };
			for (int i = 0; i < expiries.length; i++) {
				int id = 101 + i;
				String name = "group-" + id;
				groups.save(new GroupData(id, "owner", name, "description", 1L, null, false,
						ApprovalThreshold.ONE, 10, 1440, new byte[64], 0, name));
				groups.save(new GroupInviteData(id, "owner", "C", expiries[i], new byte[64]));
			}
			for (int i = 0; i < expiries.length; i++) {
				String invitee = String.valueOf((char) ('A' + i));
				if (!invitee.equals("C"))
					groups.save(new GroupInviteData(103, "owner", invitee, expiries[i], new byte[64]));
			}
			repository.saveChanges();
		}
	}

	@Test
	public void groupApiOmitsExpiredInvites() {
		List<GroupInviteData> invites = new GroupsResource().getInvitesByGroupId(103);
		assertEquals(List.of("B", "D"), invites.stream().map(GroupInviteData::getInvitee).toList());
	}

	@Test
	public void inviteeApiOmitsExpiredInvites() {
		List<GroupInviteData> invites = new GroupsResource().getInvitesByInvitee("C");
		assertEquals(List.of(102, 104), invites.stream().map(GroupInviteData::getGroupId).toList());
	}

	@Test
	public void bothListsUseTheSameStrictExpiryBoundary() throws DataException {
		assertLists(EXPIRY - 1, null, null, false, List.of("B", "C", "D"), List.of(102, 103, 104));
		assertLists(EXPIRY, null, null, false, List.of("B", "D"), List.of(102, 104));
		assertLists(EXPIRY + 1, null, null, false, List.of("B", "D"), List.of(102, 104));
	}

	@Test
	public void bothListsFilterBeforePagination() throws DataException {
		assertLists(EXPIRY, null, null, true, List.of("D", "B"), List.of(104, 102));
		assertLists(EXPIRY, 1, 0, false, List.of("B"), List.of(102));
		assertLists(EXPIRY, 1, 1, false, List.of("D"), List.of(104));
		assertLists(EXPIRY, 1, 0, true, List.of("D"), List.of(104));
		assertLists(EXPIRY, 1, 1, true, List.of("B"), List.of(102));
		assertLists(EXPIRY, null, 2, true, List.of(), List.of());
	}

	@Test
	public void onlyPermanentInvitesAreVisibleBeforeTimeSync() throws DataException {
		assertLists(null, null, null, false, List.of("B"), List.of(102));
	}

	@Test
	public void listingDoesNotRemoveHistoricalInvites() throws DataException {
		assertLists(EXPIRY, null, null, false, List.of("B", "D"), List.of(102, 104));
		try (Repository repository = RepositoryManager.getRepository()) {
			GroupRepository groups = repository.getGroupRepository();
			assertEquals(Long.valueOf(EXPIRY), groups.getInvite(103, "C").getExpiry());
			assertNotNull(groups.getInvite(103, "C", EXPIRY - 1));
			assertNull(groups.getInvite(103, "C", EXPIRY));
			assertTrue(groups.inviteExists(103, "C", EXPIRY - 1));
			assertFalse(groups.inviteExists(103, "C", EXPIRY));
		}
	}

	private static void assertLists(Long now, Integer limit, Integer offset, boolean reverse,
			List<String> expectedInvitees, List<Integer> expectedGroups) throws DataException {
		try (Repository repository = RepositoryManager.getRepository()) {
			AtomicInteger reads = new AtomicInteger();
			GroupRepository groups = new HSQLDBGroupRepository((HSQLDBRepository) repository, () -> {
				reads.incrementAndGet();
				return now;
			});

			List<GroupInviteData> byGroup = groups.getInvitesByGroupId(103, limit, offset, reverse);
			assertEquals(1, reads.get());
			assertEquals(expectedInvitees, byGroup.stream().map(GroupInviteData::getInvitee).toList());

			List<GroupInviteData> byInvitee = groups.getInvitesByInvitee("C", limit, offset, reverse);
			assertEquals(2, reads.get());
			assertEquals(expectedGroups, byInvitee.stream().map(GroupInviteData::getGroupId).toList());
		}
	}
}
