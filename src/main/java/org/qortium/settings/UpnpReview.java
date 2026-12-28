package org.qortium.settings;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;

/** A review is local to one loaded settings revision. Neither its ID nor the mapping flags are consent. */
@XmlAccessorType(XmlAccessType.FIELD)
public class UpnpReview {
	public String reviewId;
	public int peerPort;
	public int dataPort;
	public boolean preference;
	public boolean ipAllowed;
	public boolean confirmed;
	public boolean eligible;
	public boolean restartRequired;
	public boolean peerMapped;
	public boolean dataMapped;

	public UpnpReview() {
	}

	UpnpReview(Settings settings, String reviewId, boolean confirmed, boolean restartRequired) {
		this.reviewId = reviewId;
		this.peerPort = settings.getListenPort();
		this.dataPort = settings.getQDNListenPort();
		this.preference = settings.isUPnPEnabled();
		this.ipAllowed = settings.isIPAllowed();
		this.confirmed = confirmed;
		this.eligible = settings.shouldMapPorts();
		this.restartRequired = restartRequired;
	}
}
