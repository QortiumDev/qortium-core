package org.qortium.data.arbitrary;

import org.qortium.data.network.PeerData;
import org.qortium.network.Peer;
import org.qortium.network.PeerAddress;
import org.qortium.network.PeerKey;
import org.qortium.network.PeerList;

/**
 * Stores response information for arbitrary file list requests.
 *
 * Note: Inherits from ArbitraryRelayInfo which stores PeerData (lightweight)
 * instead of Peer (heavy) to prevent memory leaks.
 */
public class ArbitraryFileListResponseInfo extends ArbitraryRelayInfo {

    // When the holder claims direct connectability, the sender of the file list response can
    // still relay the chunks if the direct dial fails. Stored as lightweight PeerData for the
    // same memory-leak reason as the parent's peer field. Null when no fallback exists.
    private PeerData relayFallbackPeerData;
    private PeerKey relayFallbackKey;

    public ArbitraryFileListResponseInfo(String hash58, String signature58, Peer peer, String nodeId, Long timestamp, Long requestTime, Integer requestHops, Boolean isDirectConnectable) {
        super(hash58, signature58, peer, nodeId, timestamp, requestTime, requestHops, isDirectConnectable);
        //    Chunk , File       , peer
    }

    /** A direct offer names the holder. A relayed offer must follow its actual sender. */
    public Peer getSource(PeerList handshakedPeers) {
        if (!Boolean.TRUE.equals(isDirectConnectable()))
            return getPeer(handshakedPeers);

        String holder = getNodeId();
        if (getPeerData() == null || holder == null || holder.isBlank())
            return null;

        PeerAddress address = getPeerData().getAddress();
        Peer preferred = handshakedPeers.resolve(PeerKey.of(address, holder));
        if (preferred != null)
            return preferred;

        // Duplicate connections are settled by node identity across both transports.
        // Reuse a completed handshake before dialing. Queued chunks and relays
        // still follow the transport of the peer actually selected.
        PeerAddress.Kind other = address.isI2P() ? PeerAddress.Kind.IP : PeerAddress.Kind.I2P;
        return handshakedPeers.resolve(new PeerKey(other, holder, null));
    }

    public void setRelayFallbackPeer(Peer sender) {
        this.relayFallbackPeerData = sender.getPeerData();
        this.relayFallbackKey = PeerKey.of(sender);
    }

    public Peer getRelayFallbackPeer(PeerList handshakedPeers) {
        return handshakedPeers.resolve(relayFallbackKey);
    }

    public PeerData getRelayFallbackPeerData() {
        return this.relayFallbackPeerData;
    }

}
