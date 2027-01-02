package org.qortium.network;

/**
 * A lightweight key for queued work. Keep transports separate even when a
 * node uses both. Without a known identity only the exact endpoint can match.
 */
public record PeerKey(PeerAddress.Kind transport, String nodeId, PeerAddress endpoint) {
    public static PeerKey of(Peer peer) {
        return of(peer.getPeerData().getAddress(), peer.getPeersNodeId());
    }

    public static PeerKey of(PeerAddress address, String nodeId) {
        if (nodeId == null || nodeId.isBlank())
            return new PeerKey(address.getKind(), null, address);

        return new PeerKey(address.getKind(), nodeId, null);
    }
}
