package org.qortium.controller.arbitrary;

import org.junit.Before;
import org.junit.Test;
import org.qortium.controller.arbitrary.ArbitraryDataFileManager.PendingRelayForward;
import org.qortium.controller.arbitrary.ArbitraryDataFileManager.RelayKey;
import org.qortium.controller.arbitrary.ArbitraryDataFileRequestThread.PendingChunk;
import org.qortium.data.arbitrary.ArbitraryFileListResponseInfo;
import org.qortium.data.arbitrary.ArbitraryRelayInfo;
import org.qortium.data.network.PeerData;
import org.qortium.network.Peer;
import org.qortium.network.PeerAddress;
import org.qortium.network.PeerList;
import org.qortium.network.message.GetArbitraryDataFileMessage;
import org.qortium.test.common.Common;

import java.util.List;

import static org.junit.Assert.*;

public class ArbitraryDataFilePeerReplacementTests extends Common {
    private static final String I2P = "abcdefghijklmnopqrstuvwxyz234567abcdefghijklmnopqrst.b32.i2p";

    private static class TestPeer extends Peer {
        TestPeer(String address, String id) {
            super(new PeerData(new PeerAddress(address)), Peer.NETWORKDATA);
            setPeersNodeId(id);
        }
    }

    @Before
    public void setup() throws Exception {
        Common.useDefaultSettings();
    }

    private static Peer peer(int port, String id) {
        return new TestPeer("127.0.0.1:" + port, id);
    }

    private static ArbitraryFileListResponseInfo offer(Peer sender) {
        return new ArbitraryFileListResponseInfo("chunk", "resource", sender, "holder", 1L, 0L, 1, false);
    }

    private static PendingRelayForward forward(Peer requester) {
        var request = new GetArbitraryDataFileMessage(new byte[64], new byte[32]);
        request.setId(17);
        return new PendingRelayForward(requester, request);
    }

    @Test
    public void queuedWorkFollowsReplacementEvenWithAnotherNodeOnTheSameHost() {
        Peer incoming = peer(51234, "sender");
        Peer replacement = peer(9102, "sender");
        Peer neighbor = peer(9103, "neighbor");
        var response = offer(incoming);
        var chunk = new PendingChunk(response);
        var route = new ArbitraryRelayInfo("chunk", "resource", incoming, "holder", 1L, 0L, 1, true);
        var pending = forward(incoming);

        assertSame(incoming, chunk.getAvailablePeers(new PeerList(List.of(incoming))).get(0));
        for (var members : List.of(List.of(neighbor, replacement), List.of(replacement, neighbor))) {
            var peers = new PeerList(members);
            assertSame(replacement, response.getSource(peers));
            assertSame(replacement, route.getPeer(peers));
            assertSame(replacement, pending.getRequestingPeer(peers));
            assertSame(replacement, chunk.getAvailablePeers(peers).get(0));
        }
        assertEquals(17, pending.messageId);
        assertEquals(new RelayKey("chunk", incoming), new RelayKey("chunk", replacement));
        assertNotEquals(new RelayKey("chunk", incoming), new RelayKey("other", replacement));
        chunk.addPeer(replacement);
        assertEquals(List.of(replacement.getPeerData()), chunk.getAvailablePeerData());
    }

    @Test
    public void anotherNodeCannotTakeOverEvenIfItReusesTheOldPort() {
        Peer incoming = peer(51234, "sender");
        for (int port : List.of(9103, 51234)) {
            Peer other = peer(port, "holder");
            var peers = new PeerList(List.of(other));
            var response = offer(incoming);
            var chunk = new PendingChunk(response);
            assertNull(response.getSource(peers));
            assertNull(forward(incoming).getRequestingPeer(peers));
            assertTrue(chunk.getAvailablePeers(peers).isEmpty());
            assertTrue(chunk.getAvailablePeerData().isEmpty());
            assertNotEquals(new RelayKey("chunk", incoming), new RelayKey("chunk", other));
        }
    }

    @Test
    public void keepSeparateSourcesAndPreferNewConnectionDuringOverlap() {
        Peer incoming = peer(51234, "first");
        Peer second = peer(9103, "second");
        Peer replacement = peer(9102, "first");
        var chunk = new PendingChunk(offer(incoming));
        chunk.addPeer(second);
        var sources = chunk.getAvailablePeers(new PeerList(List.of(incoming, second, replacement)));
        assertEquals(2, sources.size());
        assertSame(replacement, sources.get(0));
        assertSame(second, sources.get(1));
        assertSame(second, chunk.getAvailablePeers(new PeerList(List.of(second))).get(0));
    }

    @Test
    public void directDialAndFallbackTrackDifferentIdentities() {
        var direct = new ArbitraryFileListResponseInfo("chunk", "resource", peer(9101, null),
                "holder", 1L, 0L, 1, true);
        Peer holder = peer(9102, "holder");
        Peer relay = peer(9103, "relay");
        var peers = new PeerList(List.of(peer(9101, "neighbor"), relay, holder));
        assertNull(direct.getRelayFallbackPeer(peers));
        direct.setRelayFallbackPeer(peer(51234, "relay"));
        assertSame(holder, direct.getSource(peers));
        assertSame(relay, direct.getRelayFallbackPeer(peers));
        assertNull(direct.getRelayFallbackPeer(new PeerList(List.of(holder))));
        assertNull(direct.getSource(new PeerList(List.of(relay))));
    }

    @Test
    public void withoutIdentityOnlyAnExactEndpointCanMatch() {
        var response = offer(peer(9101, null));
        Peer neighbor = peer(9102, null);
        Peer exact = peer(9101, null);
        assertNull(response.getPeer(new PeerList(List.of(neighbor))));
        assertSame(exact, response.getPeer(new PeerList(List.of(neighbor, exact))));
    }

    @Test
    public void directOfferCanUseAnExistingConnectionToTheHolderBeforeDialing() {
        Peer advertised = peer(9101, null);
        Peer neighbor = peer(9101, "neighbor");
        Peer holder = new TestPeer(I2P, "holder");
        var direct = new ArbitraryFileListResponseInfo("chunk", "resource", advertised,
                "holder", 1L, 0L, 1, true);
        var peers = new PeerList(List.of(neighbor, holder));
        assertSame(holder, direct.getSource(peers));
        assertNull(direct.getSource(new PeerList(List.of(neighbor, new TestPeer(I2P, "other")))));

        // Once selected, queued work stays on the actual connection's transport.
        var selected = new ArbitraryFileListResponseInfo("chunk", "resource", direct.getSource(peers),
                "holder", 1L, 0L, 1, true);
        var chunk = new PendingChunk(selected);
        assertSame(holder, chunk.getAvailablePeers(peers).get(0));
        assertTrue(chunk.getAvailablePeers(new PeerList(List.of(peer(9102, "holder")))).isEmpty());
    }

    @Test
    public void directOfferPrefersItsAdvertisedTransportAndRequiresAnIdentity() {
        Peer ip = peer(9102, "holder");
        Peer i2p = new TestPeer(I2P, "holder");
        var advertised = new TestPeer(I2P, null);
        var direct = new ArbitraryFileListResponseInfo("chunk", "resource", advertised,
                "holder", 1L, 0L, 1, true);
        assertSame(ip, direct.getSource(new PeerList(List.of(ip))));
        assertSame(i2p, direct.getSource(new PeerList(List.of(ip, i2p))));
        assertSame(i2p, direct.getSource(new PeerList(List.of(i2p, ip))));
        var unnamed = new ArbitraryFileListResponseInfo("chunk", "resource", advertised,
                null, 1L, 0L, 1, true);
        assertNull(unnamed.getSource(new PeerList(List.of(i2p))));
    }

    @Test
    public void aRelayCannotSwitchTransports() {
        Peer ip = peer(9102, "sender");
        Peer i2p = new TestPeer(I2P, "sender");
        assertNull(offer(ip).getSource(new PeerList(List.of(i2p))));
        assertNull(forward(i2p).getRequestingPeer(new PeerList(List.of(ip))));
        assertNotEquals(new RelayKey("chunk", ip), new RelayKey("chunk", i2p));
    }
}
