package org.qortium.settings;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.UnmarshalException;
import javax.xml.bind.Unmarshaller;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlTransient;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import javax.xml.transform.stream.StreamSource;

import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bitcoinj.base.Base58;
import org.eclipse.persistence.exceptions.XMLMarshalException;
import org.eclipse.persistence.jaxb.JAXBContextFactory;
import org.eclipse.persistence.jaxb.UnmarshallerProperties;
import org.eclipse.persistence.oxm.annotations.XmlReadOnly;
import org.qortium.block.BlockChain;
import org.qortium.controller.PirateChainWalletController;
import org.qortium.controller.arbitrary.ArbitraryDataStorageManager.StoragePolicy;
import org.qortium.crosschain.BitcoinyChainSpec;
import org.qortium.crosschain.BitcoinyChainSpecs;
import org.qortium.crosschain.BitcoinyNetwork;
import org.qortium.crosschain.ChainableServer;
import org.qortium.crosschain.ElectrumX;
import org.qortium.crosschain.ForeignBlockchainRegistry;
import org.qortium.crosschain.PirateChain.PirateChainNet;
import org.qortium.crypto.ElectrumSSLSocketFactory;
import org.qortium.network.message.MessageType;
import org.qortium.transform.Transformer;
import org.qortium.utils.EnumUtils;

// All properties to be converted to JSON via JAXB
@XmlAccessorType(XmlAccessType.FIELD)
@SuppressWarnings("FieldCanBeLocal")
public class Settings {

	public enum AutoUpdateMode {
		OFF,
		CHECK_ONLY,
		NOTIFY,
		INSTALL
	}

	/** Network transports a node may use, in preference order (see {@code allowedTransports}). TOR reserved for later. */
	public enum Transport {
		IP,
		I2P
	}

	// New in v5.1.0 - Dedicated Ports for Data Flows; NetworkData Class
	private static final int MAINNET_QDN_LISTEN_PORT = 14894;
	private static final int TESTNET_QDN_LISTEN_PORT = 24894;

	private static final int MAINNET_LISTEN_PORT = 14892;
	private static final int TESTNET_LISTEN_PORT = 24892;

	private static final int MAINNET_API_PORT = 14891;
	private static final int TESTNET_API_PORT = 24891;

	private static final int MAINNET_DOMAIN_MAP_PORT = 80;
	private static final int TESTNET_DOMAIN_MAP_PORT = 8080;

	private static final int MAINNET_GATEWAY_PORT = 80;
	private static final int TESTNET_GATEWAY_PORT = 8080;

	private static final int MAINNET_DEV_PROXY_PORT = 14893;
	private static final int TESTNET_DEV_PROXY_PORT = 24893;

	private static final Logger LOGGER = LogManager.getLogger(Settings.class);
	private static final String DEFAULT_SSL_KEYSTORE_PASSWORD = "default";
	private static final String PIRATE_UNIFIED_V1_2_5_QDN_SIGNATURE =
			"5D94EoVU8wN1kuHYuvtA2E5xkFXo69dDugoG26GVaaWaD2v781HNLtFLmMrmiBzFByyRArS1x8Z7J6p1y4EnYQri";
	private static final int GENERATED_SSL_KEYSTORE_PASSWORD_BYTES = 32;
	private static final SecureRandom SECURE_RANDOM = new SecureRandom();
	private static final String SETTINGS_FILENAME = "settings.json";
	private static final ObjectMapper SETTINGS_JSON_MAPPER = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
	private static final TypeReference<LinkedHashMap<String, Object>> SETTINGS_MAP_TYPE = new TypeReference<LinkedHashMap<String, Object>>() {};
	private static final TypeReference<LinkedHashMap<String, LinkedHashMap<String, BitcoinyServerSettings>>> BITCOINY_SERVERS_MAP_TYPE = new TypeReference<LinkedHashMap<String, LinkedHashMap<String, BitcoinyServerSettings>>>() {};
	@XmlTransient
	private static final Map<String, WritableSetting> WRITABLE_SETTINGS = buildWritableSettings();

	// Properties
	private static Settings instance;
	@XmlTransient
	private static Path activeSettingsPath;
	@XmlTransient
	private static final LinkedHashSet<String> pendingRestartSettings = new LinkedHashSet<>();

	// Settings, and other config files
	private String userPath;

	// General
	// Full language tag (e.g. "zh-CN") rather than bare language (e.g. "zh"),
	// otherwise region-specific bundles like zh_CN/zh_TW can never be matched.
	private String localeLang = Locale.getDefault().toLanguageTag();

	// Common to all networking (API/P2P)
	private String bindAddress = "::"; // Use IPv6 wildcard to listen on all local addresses
    private final String bindAddressFallback = "0.0.0.0"; // Some systems are unable to bind using IPv6

	// API-related
	private boolean apiEnabled = true;
	private Integer apiPort;
	private boolean apiWhitelistEnabled = true;
	private String[] apiWhitelist = new String[] {
		"::1", "127.0.0.1"
	};
	private boolean publicApiWhitelistEnabled = false;
	private String[] publicApiWhitelist = new String[0];
	private String[] publicApiPaths = new String[0];
	/** Whether a request carrying the node's API key bypasses the IP/path API access rules. */
	private boolean apiKeyRemoteAccessEnabled = true;
	/** Maximum body accepted from an anonymous public transaction builder/submission request. */
	private long publicApiWriteMaxBodySize = 256L * 1024L;
	/** Per-client sustained request rate for lightweight public builders. */
	private int publicApiBuilderRequestsPerMinute = 120;
	/** Immediate per-client burst accepted for lightweight public builders. */
	private int publicApiBuilderRateLimitBurst = 30;
	/** Maximum public builder requests executing at once across all remote clients. */
	private int publicApiBuilderMaxConcurrentRequests = 16;
	/** Per-client sustained request rate for bounded private-group protocol reads. */
	private int publicChatReadRequestsPerMinute = 120;
	/** Immediate per-client burst accepted for bounded private-group protocol reads. */
	private int publicChatReadRateLimitBurst = 30;
	/** Maximum bounded private-group protocol reads executing across all remote clients. */
	private int publicChatReadMaxConcurrentRequests = 16;
	/** Per-client sustained request rate for signed transaction submission. */
	private int publicApiProcessRequestsPerMinute = 240;
	/** Immediate per-client burst accepted for signed transaction submission. */
	private int publicApiProcessRateLimitBurst = 60;
	/** Maximum public transaction submissions executing at once across all remote clients. */
	private int publicApiProcessMaxConcurrentRequests = 32;
	/** Maximum expensive public QDN build/read requests executing at once. */
	private int publicQdnApiMaxConcurrentRequests = 2;

	/** Storage location for API key file (Nov 2021 onwards) */
	private String apiKeyPath = System.getProperty("user.dir");
	private String ourExternalIpAddress = null;
	private Boolean apiRestricted;
	private boolean apiLoggingEnabled = false;
	private boolean apiDocumentationEnabled = false;
	// Both of these need to be set for API to use SSL
	private String sslKeystorePathname = "QortiumKeyStore.jks";
	@XmlReadOnly
	@Schema(hidden = true)
	private String sslKeystorePassword = DEFAULT_SSL_KEYSTORE_PASSWORD;

	// Domain mapping
	private Integer domainMapPort;
	private boolean domainMapEnabled = false;
	private boolean domainMapLoggingEnabled = false;
	private List<DomainMap> domainMap = null;
	/**
	 * Public gateway origin (e.g. {@code https://qdn.qortium.app}) that pages served through the domain
	 * map use to link to QDN resources OTHER than the one mapped to their own host. A domain-mapped host
	 * renders exactly one resource at its root, so it has no {@code /{service}/{name}} route of its own.
	 * Optional; when unset, cross-resource links on domain-mapped hosts fall back to the same origin
	 * (and 404) as before.
	 */
	private String domainMapGatewayUrl = null;

	// Gateway
	private Integer gatewayPort;
	private boolean gatewayEnabled = false;
	private boolean gatewayLoggingEnabled = false;
	private boolean gatewayLoopbackEnabled = false;

	// Developer Proxy
	private Integer devProxyPort;
	private boolean devProxyEnabled = false;
	private boolean devProxyLoggingEnabled = false;
	private boolean devProxyUnsafeEvalEnabled = false;

	// Specific to this node
	private boolean wipeUnconfirmedOnStart = false;
	/** Maximum number of unconfirmed transactions allowed per account */
	private int maxUnconfirmedPerAccount = 25;
	/** Max milliseconds into future for accepting new, unconfirmed transactions */
	private int maxTransactionTimestampFuture = 30 * 60 * 1000; // milliseconds

	/** Maximum number of CHAT transactions allowed per account in recent timeframe */
	private int maxRecentChatMessagesPerAccount = 250;
	/** Maximum age of a CHAT transaction to be considered 'recent' */
	private long recentChatMessagesMaxAge = 60 * 60 * 1000L; // milliseconds
	/** How long transient chat messages remain available from the dedicated chat store */
	private long chatMessageRetentionPeriod = 24 * 60 * 60 * 1000L; // milliseconds

	/** Whether and how this node checks, reports, or installs approved auto-updates. */
	private AutoUpdateMode autoUpdateMode = null;
	/** Whether we check, restart node without connected peers */
	private boolean autoRestartEnabled = false;
	/** How long between repository backups (ms), or 0 if disabled. */
	private long repositoryBackupInterval = 0; // ms
	/** Whether to show a notification when we backup repository. */
	private boolean showBackupNotification = false;
	/** Minimum time between repository maintenance attempts (ms) */
	private long repositoryMaintenanceMinInterval = 3 * 24 * 60 * 60 * 1000L; // 3 days (ms) default
	/** Maximum time between repository maintenance attempts (ms) (0 if disabled). */
	private long repositoryMaintenanceMaxInterval = 14 * 24 * 60 * 60 * 1000L; // 14 days (ms) default
	/** Whether to show a notification when we run scheduled maintenance. */
	private boolean showMaintenanceNotification = false;
	/** How long between repository checkpoints (ms). */
	private long repositoryCheckpointInterval = 60 * 60 * 1000L; // 1 hour (ms) default
	/** Whether to show a notification when we perform repository 'checkpoint'. */
	private boolean showCheckpointNotification = false;
	/* How many blocks to cache locally. Defaulted to 10, which covers a typical Synchronizer request + a few spare - increased to 100 */
	private int blockCacheSize = 100;

	/** HSQLDB cache_rows: max rows kept in memory. */
	private int hsqldbCacheRows = 50000;
	/** HSQLDB cache_size: max size of data cache in KB. */
	private int hsqldbCacheSize = 65536;

	/** Maximum number of transactions for the block minter to include in a block */
	private int maxTransactionsPerBlock = 100;

	/** How long to keep old, full, AT state data (ms). */
	private long atStatesMaxLifetime = 5 * 24 * 60 * 60 * 1000L; // milliseconds
	/** How often to attempt AT state trimming (ms). */
	private long atStatesTrimInterval = 5678L; // milliseconds
	/** Block height range to scan for trimmable AT states.<br>
	 * This has a significant effect on execution time. */
	private int atStatesTrimBatchSize = 100; // blocks
	/** Max number of AT states to trim in one go. */
	private int atStatesTrimLimit = 4000; // records

	/** How often to attempt online accounts signatures trimming (ms). */
	private long onlineSignaturesTrimInterval = 9876L; // milliseconds
	/** Block height range to scan for trimmable online accounts signatures.<br>
	 * This has a significant effect on execution time. */
	private int onlineSignaturesTrimBatchSize = 100; // blocks

	/** Lite nodes don't sync blocks, and instead request "derived data" from peers */
	private boolean lite = false;

	/** Whether we should prune old data to reduce database size
	 * This prevents the node from being able to serve older blocks - No longer used */
	private boolean topOnly = false;
	/** The amount of recent blocks we should keep when pruning */
	private int pruneBlockLimit = 6000;

	/** How often to attempt AT state pruning (ms). */
	private long atStatesPruneInterval = 3219L; // milliseconds
	/** Block height range to scan for prunable AT states.<br>
	 * This has a significant effect on execution time. */
	private int atStatesPruneBatchSize = 25; // blocks

	/** How often to attempt block pruning (ms). */
	private long blockPruneInterval = 3219L; // milliseconds
	/** Block height range to scan for prunable blocks.<br>
	 * This has a significant effect on execution time. */
	private int blockPruneBatchSize = 10000; // blocks

	/** Whether we should archive old data to reduce the database size */
	private boolean archiveEnabled = true;
	/** How often to attempt archiving (ms). */
	private long archiveInterval = 7171L; // milliseconds
	/** Serialization version to use when building an archive */
	private int defaultArchiveVersion = 1;

	/** Deprecated hosted whole-database bootstrap input. Retained only so old settings parse safely. */
	private Boolean bootstrap = null;

	/** Registered names integrity check */
	private boolean namesIntegrityCheckEnabled = false;

	// Peer-to-peer related
	private boolean isTestNet = false;
	/** Single node testnet mode */
	private boolean singleNodeTestnet = false;
	/** Port number for inbound peer-to-peer connections. */
	private Integer listenPort;
	private Integer listenDataPort;
	/** Whether to attempt to open the listen port via UPnP */
	private boolean uPnPEnabled = true;

	// Stored only in the operator's local JSON. Never exposed as a writable setting or
	// echoed by GET /admin/settings. The review ID is short-lived and never persisted.
	@XmlReadOnly
	@Schema(hidden = true)
	private String uPnPConfirmedFor;

	@XmlTransient
	private boolean upnpConfirmed;
	@XmlTransient
	private final String upnpReviewId = UUID.randomUUID().toString();
	/** Minimum number of peers to allow block minting / synchronization. */
	private int minBlockchainPeers = 3;
	/** Target number of outbound connections to peers we should make. */
	private int minOutboundPeers = 16;
	/** Maximum number of peer connections we allow. */
	private int maxPeers = 32;
	/** Number of slots to reserve for QDN data transfers */
	private int maxDataPeers = 64;
	/** Minimum number of data peer connections to preserve; age-based disconnects are skipped at or below this */
	private int minDataPeers = 3;
	/** Maximum number of threads for network engine. */
	private int maxNetworkThreadPoolSize = 512;
	/** Maximum number of threads for network proof-of-work compute, used during handshaking. */
	private int networkPoWComputePoolSize = 4;
	/** Maximum number of retry attempts if a peer fails to respond with the requested data */
	private int maxRetries = 3;

	/** The number of seconds of no activity before recovery mode begins */
	public long recoveryModeTimeout = 9999999999999L;

	/** Deprecated compatibility inputs retained only so managed upgrades can fail closed. */
	private Boolean recoveryWatchdogEnabled = null;
	private Boolean developmentPeerClaimOrphaningEnabled = null;

	/** Minimum peer version number required in order to sync with them */
	private String minPeerVersion = "1.0.0";

	/** Whether to allow connections with peers below minPeerVersion
	 * If true, we won't sync with them but they can still sync with us, and will show in the peers list
	 * If false, sync will be blocked both ways, and they will not appear in the peers list */
	private boolean allowConnectionsWithOlderPeerVersions = false;

	/** Minimum time (in seconds) that we should attempt to remain connected to a peer for */
	private int minPeerConnectionTime = 2 * 60 * 60; // seconds = 2hrs
	/** Maximum time (in seconds) that we should attempt to remain connected to a peer for */
	private int maxPeerConnectionTime = 6 * 60 * 60; // seconds = 6hrs
	/** Maximum meaningful-payload idle time for an outbound data peer before voluntary rotation. */
	private Integer maxDataPeerIdleTime = null; // effective default: 30 minutes
	/**
	 * Deprecated one-release compatibility alias for {@code maxDataPeerIdleTime}.
	 * This no longer means total connection age.
	 */
	private Integer maxDataPeerConnectionTime = null;

	/**
	 * Maximum time (ms) to wait for a PING reply before disconnecting a chain peer as unresponsive.
	 * Defaults to the previous hard-coded {@code SYNC_RESPONSE_TIMEOUT} (4s) used for chain pings, so
	 * ordinary nodes are unaffected. On a slow last-mile link (tens of kbps), a PONG can legitimately
	 * queue behind other traffic well past 4s even though the peer is alive and well; raising this to
	 * 20-30s lets such a node keep its chain peers instead of losing them to "no ping received" every
	 * ~40s ping interval. A ceiling still applies so a genuinely dead peer is detected in bounded time.
	 */
	private int peerPingTimeoutMillis = 4000;

	/**
	 * Number of CONSECUTIVE missed pings (PONG not received within {@code peerPingTimeoutMillis})
	 * before a chain peer is disconnected as unresponsive. Defaults to 3, so ordinary nodes tolerate up
	 * to two isolated slow/late PONGs before giving up on a peer, instead of disconnecting on the very
	 * first one. One late PONG on a saturated link means slow, not dead: genuinely dead TCP connections
	 * are already torn down by socket errors independently of this, and a truly unresponsive (zombie)
	 * peer is still removed within roughly {@code peerPingFailureThreshold} ping intervals (~40s each).
	 * Set to 1 to restore the previous instant-disconnect-on-first-miss behavior.
	 */
	private int peerPingFailureThreshold = 3;

	/**
	 * Ordered list of allowed network transports. Presence = enabled, order = preference (first =
	 * preferred). A single element means that transport only — e.g. {@code [I2P]} is I2P-only (no
	 * direct TCP at all: not bound, advertised, or dialled), {@code [IP]} is TCP-only. When absent
	 * (null) the effective default is [IP, I2P] — see {@link #getAllowedTransports()}. Left null so
	 * MOXy replaces rather than appends to a pre-populated list when unmarshalling JSON.
	 * <p>
	 * Bound as raw Strings (not {@code List<Transport>}) deliberately: MOXy silently DROPS unknown
	 * enum constants when binding a {@code List<enum>}, so a typo like {@code "TOR"} would quietly
	 * disable a real transport. Keeping the raw names lets {@link #validate()} reject unknown/empty/
	 * duplicate values with a clear error and normalise case identically to the writable PATCH path.
	 */
	private List<String> allowedTransports = null;
	/** SAM bridge host for the initial external-i2pd provider. */
	private String i2pSamHost = "127.0.0.1";
	/** SAM bridge port for the initial external-i2pd provider. */
	private int i2pSamPort = 7656;
	/** Persistent I2P key file for the chain-network destination. */
	private String i2pChainKeyFile = "i2p/chain.keys";
	/** Persistent I2P key file for the QDN data-network destination. */
	private String i2pDataKeyFile = "i2p/data.keys";
	/** Future switch for an embedded Java I2P router behind the same transport seam. */
	private boolean i2pEmbeddedRouter = false;
	/** Diagnostic: when true, append every received PEERS gossip message (chain and data networks) to a local JSONL file. */
	private boolean recordPeerExchange = false;

	/** Whether to sync multiple blocks at once in normal operation */
	private boolean fastSyncEnabled = true;
	/** Whether to sync multiple blocks at once when the peer has a different chain */
	private boolean fastSyncEnabledWhenResolvingFork = true;
	/** Maximum number of blocks to request at once */
	private int maxBlocksPerRequest = 100;
	/** Maximum number of blocks this node will serve in a single response */
	private int maxBlocksPerResponse = 200;

	/**
	 * Maximum time (ms) to wait for a single-block (GET_BLOCK) response during slow sync. Defaults to
	 * the previous hard-coded {@code SYNC_RESPONSE_TIMEOUT} (4s). Raise this on slow links so a block
	 * that is legitimately still in flight isn't abandoned before it can arrive.
	 */
	private int singleBlockResponseTimeout = 4000;

	/**
	 * Maximum time (ms) to wait for a batched GET_BLOCKS response during fast sync. Defaults to the
	 * previous hard-coded {@code FETCH_BLOCKS_TIMEOUT} (10s). Raise this on slow links, typically
	 * together with a reduced {@code maxBlocksPerRequest}, so a byte-bounded batched response has time
	 * to arrive.
	 */
	private int blocksBatchResponseTimeout = 10000;

	/**
	 * Whether a GET_BLOCKS response timeout during fast sync automatically halves the requested block
	 * count for that peer (floor 1) and retries immediately, within the current sync session, instead of
	 * giving up the whole round on one timeout. A successful response at a degraded count lets the next
	 * request try double the count again (capped at {@code maxBlocksPerRequest}). This state is scoped to
	 * one synchronization attempt and is not persisted. All retries share at most two configured response
	 * windows, including request queueing time. Shutdown or interruption cancels before another attempt.
	 * A terminal failure uses the normal slow-sync fallback and leaves existing peer-failure accounting
	 * unchanged. Defaults to true; set false to restore fixed-count, single-attempt behavior.
	 */
	private boolean blocksBatchAutoDegrade = true;

	/** Whether to answer peers' requests for block-archive manifests and chunks (archive distribution). */
	private boolean archiveServingEnabled = true;
	/** Whether to rebuild state from downloaded archive chunks using trusted fast-replay during sync.
	 *  Inert unless the chain config pins a checkpoint to act as the trust floor (so this only engages where a
	 *  checkpoint exists — currently previewnet; mainnet/testnet have none and are unaffected). */
	private boolean archiveFastReplayEnabled = true;
	/** Deprecated compatibility input from the retired hosted whole-database bootstrap path. */
	private Boolean archiveFastReplayOnlyWhenBootstrapDisabled = null;

	// Which blockchains this node is running
	@XmlJavaTypeAdapter(WalletsMapXmlAdapter.class)
	private Map<String, Boolean> wallets = new HashMap<>();
	private String blockchainConfig = null; // use default from resources
	@XmlJavaTypeAdapter(StringMapXmlAdapter.class)
	private Map<String, String> bitcoinyNetworks = defaultBitcoinyNetworks();
	@XmlJavaTypeAdapter(BitcoinyServersMapXmlAdapter.class)
	private Map<String, Map<String, BitcoinyServerSettings>> bitcoinyServers = new LinkedHashMap<>();
	private PirateChainNet pirateChainNet = PirateChainNet.MAIN;
	// Also crosschain-related:
	/** Whether to show SysTray pop-up notifications when trade-bot entries change state */
	private boolean tradebotSystrayEnabled = false;

	/** Maximum buy attempts for each trade offer before it is considered failed, and hidden from the list */
	private int maxTradeOfferAttempts = 3;

	/** Wallets path - used for storing encrypted wallet caches for coins that require them */
	private String walletsPath = "wallets";

	/** Experimental XMR custody: opt-in, loopback API only, Linux x86_64 initially. */
	private boolean moneroWalletEnabled = false;
	private boolean moneroWalletSendEnabled = false;
	private String moneroDaemonUri = null;
	/** Explicit opt-in fallback endpoints; the legacy single URI remains the primary. */
	private List<String> moneroDaemonUris = List.of();

	private int arrrDefaultBirthday = 2000000;
	/**
	 * Opt-in gate for the persistent Pirate Unified wallet implementation.
	 * Existing legacy wallets must be opened once with this disabled so Core can
	 * record their one-way address identity before the native-library restart.
	 */
	private boolean pirateChainWalletUnified = false;
	/** Immutable QDN transaction signature for the reviewed official v1.2.5 Unified native wallet bundle. */
	private String pirateChainWalletQdnSignature = PIRATE_UNIFIED_V1_2_5_QDN_SIGNATURE;
	/** Enables Unified native-wallet debug logging when the opt-in gate is enabled. */
	private boolean pirateChainWalletDebugLogging = false;

	// Repository related
	/** Queries that take longer than this are logged. (milliseconds) */
	private Long slowQueryThreshold = null;
	/** Repository storage path. */
	private String repositoryPath = "db";
	/** Repository connection pool size. Needs to be a bit bigger than maxNetworkThreadPoolSize */
	private int repositoryConnectionPoolSize = 1920;
	/** Whether a sustained repository probe stall should capture evidence and restart Core. */
	private boolean repositoryHealthWatchdogEnabled = true;
	/** Delay between repository health-watchdog observations. (milliseconds) */
	private long repositoryHealthCheckInterval = 30 * 1000L;
	/** Maximum age of one unfinished repository probe before emergency recovery. (milliseconds) */
	private long repositoryHealthRestartTimeout = 5 * 60 * 1000L;
	/**
	 * Chain-network bootstrap addresses, seeding Network's known-peers list at startup.
	 * Accepts clearnet (host:port) and I2P (.b32.i2p) chain-seed entries; a node only attempts
	 * entries reachable on a transport it supports. Generic settings do not select a network's
	 * seeds; deployment profiles configure them explicitly. Mirrors {@link #initialDataPeers}.
	 */
	private String[] initialPeers = new String[0];
	/**
	 * Data-layer (QDN) bootstrap addresses, seeding NetworkData's known-peers list at startup.
	 * Mirrors the chain {@code initialPeers} format. Accepts clearnet (host:port) and I2P
	 * (.b32.i2p) data-seed entries; a node only attempts entries reachable on a transport it
	 * supports. The I2P data identity is never advertised in the chain handshake, so the data
	 * layer is bootstrapped via these peers instead. Generic settings leave this list empty;
	 * deployment profiles configure network-specific data seeds explicitly.
	 */
	private String[] initialDataPeers = new String[0];
	private List<String> fixedNetwork;

	// Export/import
	private String exportPath = "qortium-backup";

	// Bootstrap
	private String bootstrapFilenamePrefix = "";

	// Deprecated hosted whole-database bootstrap sources. Retained only so old settings parse safely.
	private String[] bootstrapHosts = new String[0];

	// Lists
	private String listsPath = "lists";

	/** Array of NTP server hostnames. */
	private String[] ntpServers = new String[] {
		"pool.ntp.org",
		"0.pool.ntp.org",
		"1.pool.ntp.org",
		"2.pool.ntp.org",
		"3.pool.ntp.org",
		"asia.pool.ntp.org",
		"0.asia.pool.ntp.org",
		"1.asia.pool.ntp.org",
		"2.asia.pool.ntp.org",
		"3.asia.pool.ntp.org",
		"europe.pool.ntp.org",
		"0.europe.pool.ntp.org",
		"1.europe.pool.ntp.org",
		"2.europe.pool.ntp.org",
		"3.europe.pool.ntp.org",
		"north-america.pool.ntp.org",
		"0.north-america.pool.ntp.org",
		"1.north-america.pool.ntp.org",
		"2.north-america.pool.ntp.org",
		"3.north-america.pool.ntp.org",
		"oceania.pool.ntp.org",
		"0.oceania.pool.ntp.org",
		"1.oceania.pool.ntp.org",
		"2.oceania.pool.ntp.org",
		"3.oceania.pool.ntp.org",
		"south-america.pool.ntp.org",
		"0.south-america.pool.ntp.org",
		"1.south-america.pool.ntp.org",
		"2.south-america.pool.ntp.org",
		"3.south-america.pool.ntp.org"
	};
	/** Additional offset added to values returned by NTP.getTime() */
	private Long testNtpOffset = null;

	/* Foreign chains */

	/** The number of consecutive empty addresses required before treating a wallet's transaction set as complete */
	private int gapLimit = 3;

	/** How many wallet keys to generate when using bitcoinj as the blockchain interface (e.g. when sending coins) */
	private int bitcoinjLookaheadSize = 50;

	/** How many units of data to be kept in a blockchain cache before the cache should be reduced or cleared. */
	private int blockchainCacheLimit = 1000;

	// Data storage (QDN)

	/** Data storage enabled/disabled*/
	private boolean qdnEnabled = true;
	/** Data storage path. */
	private String dataPath = "data";
	/** Data storage path (for temporary data). Defaults to {dataPath}/_temp */
	private String tempDataPath = null;

	/** Storage policy to indicate which data should be hosted */
	private String storagePolicy = "FOLLOWED_OR_VIEWED";
	/** Exact dependency payloads protected from automatic cleanup; block policies still take precedence. */
	private List<String> qdnRetainedSignatures = new ArrayList<>();

	/** Whether, after publishing/holding our own resource, we proactively PUSH it out to a few
	 * reachable (outbound, push-capable) peers so the data reaches the network even when this node
	 * is NAT'd and cannot be pulled from. Receivers still gate acceptance on their own storage policy. */
	private boolean qdnPushOnPublishEnabled = true;

	/** Whether to remember which data was originally uploaded using this node.
	 * This prevents auto deletion of own files when storage limits are reached. */
	private boolean originalCopyIndicatorFileEnabled = true;

	/** Whether to make connections directly with peers that have the required data */
	private boolean directDataRetrievalEnabled = true;

	/**
	 * Expiry (ms) for in-flight QDN request bookkeeping (file-list and chunk request tracking).
	 * Defaults to the previous hard-coded 12s used by {@code ArbitraryDataManager}. On a slow link, one
	 * 512 KiB chunk can legitimately take minutes, so a constrained node should raise this well beyond
	 * 12s to avoid retrying requests that are simply still in flight.
	 */
	private int qdnRequestTimeoutMillis = 12000;

	/**
	 * Initial number of QDN chunks requested from a peer in the first batch of a transfer, before the
	 * ramp-up window elapses. Defaults to the previous hard-coded 10. Lower this (e.g. to 1) on very
	 * slow links to avoid overloading a low-bandwidth peer connection with parallel chunk requests.
	 */
	private int qdnInitialChunkBatchSize = 10;

	/**
	 * Maximum number of QDN chunks requested from a peer per batch once the ramp-up window has
	 * elapsed. Defaults to the previous hard-coded 40. Must be >= {@code qdnInitialChunkBatchSize}.
	 */
	private int qdnMaxChunkBatchSize = 40;

	/**
	 * Whether the per-peer QDN chunk batch size self-tunes via a feedback (AIMD) window instead of the
	 * fixed time-based ramp (starts at {@code qdnInitialChunkBatchSize} for the first few seconds, then
	 * jumps to {@code qdnMaxChunkBatchSize}). When true (default), a single shared window starts at
	 * {@code qdnInitialChunkBatchSize} and: grows by 1 (capped at {@code qdnMaxChunkBatchSize}) after a
	 * batch interval in which at least one requested chunk arrived and no tracked request expired; halves
	 * (floor 1) the moment a tracked chunk request expires. This reacts to the actual link instead of
	 * assuming a fixed ramp-up time. The {@code qdnYieldDuringSync} sync-yield cap still applies on top,
	 * unchanged. Set false to restore the previous time-based ramp exactly.
	 */
	private boolean qdnAdaptiveBatching = true;

	/**
	 * Whether to cap per-peer QDN chunk batch size while this node is NOT caught up with the chain, so
	 * bulk QDN transfer yields bandwidth to chain sync/pings on constrained links. Defaults to true.
	 * QDN downloads are never fully paused during catch-up, only slowed to {@code qdnSyncYieldBatchSize}
	 * chunks per batch, so a user browsing QDN content while their node is still syncing still sees
	 * slow progress rather than nothing at all.
	 */
	private boolean qdnYieldDuringSync = true;

	/**
	 * Effective per-peer QDN chunk batch size while {@code qdnYieldDuringSync} is true and this node is
	 * not yet caught up with the chain. Defaults to 1. Ignored once the node is up to date, at which
	 * point normal {@code qdnInitialChunkBatchSize}/{@code qdnMaxChunkBatchSize} batching applies.
	 */
	private int qdnSyncYieldBatchSize = 1;

	/** Expiry time (ms) for (unencrypted) built/cached data */
	private Long builtDataExpiryInterval = 7 * 24 * 60 * 60 * 1000L; // 7 days

	/** Whether to validate every layer when building arbitrary data, or just the final layer */
	private boolean validateAllDataLayers = false;

	/** Whether to allow public (decryptable) data to be stored */
	private boolean publicDataEnabled = true;
	/** Whether to allow private (non-decryptable) data to be stored */
	private boolean privateDataEnabled = true;

	/** Maximum total size of hosted data, in bytes. Unlimited if null */
	private Long maxStorageCapacity = null;

	/** Maximum authenticated QDN publish-builder upload size, in bytes. Anything
	 * above ArbitraryDataFile.MAX_FILE_SIZE (2 GiB) fails validation later anyway,
	 * so capping at that by default rejects doomed uploads before they are fully
	 * staged to disk. */
	private long qdnPublishMaxSize = 2L * 1024L * 1024L * 1024L;

	/** Maximum decoded public QDN publish-builder upload size, in bytes */
	private long publicQdnPublishMaxSize = 100L * 1024L * 1024L;

	/** Maximum public QDN publish-builder chunk size, in bytes */
	private long publicQdnPublishChunkMaxSize = 8L * 1024L * 1024L;

	/** Maximum concurrent public QDN chunk uploads per IP and resource */
	private int publicQdnPublishChunkSessionLimit = 4;

	/** The local hour in the day to perform a full scan of the data directory size. */
	private int dataStorageSizeCalculationHour = 23;

	/** The time in days between each full data directory size calculation. */
	private int dataStorageSizeCalculationFrequency = 1;

	/** Whether to serve QDN data without authentication */
	private boolean qdnAuthBypassEnabled = false;

	/** Limit threads per message type */
	private Set<ThreadLimit> maxThreadsPerMessageType = new HashSet<>();

	/** The number of threads per message type at which a warning should be logged.
	 * Exclude from settings.json to disable this warning. */
	private Integer threadCountPerMessageTypeWarningThreshold = null;

	/**
	 * DB Cache Enabled?
	 */
	private boolean dbCacheEnabled = true;

	/**
	 * DB Cache Thread Priority
	 *
	 * If DB Cache is disabled, then this is ignored. If value is lower then 1, than 1 is used. If value is higher
	 * than 10,, then 10 is used.
	 */
	private int dbCacheThreadPriority = 1;

	/**
	 * DB Cache Frequency
	 *
	 * The number of seconds in between DB cache updates. If DB Cache is disabled, then this is ignored.
	 */
	private int dbCacheFrequency = 1800;

	/**
	 * Network Thread Priority
	 *
	 * The Network Thread Priority
	 *
	 * The thread priority (1 is lowest, 10 is highest) of the threads used for network peer connections. This is the
	 * main thread connecting to a peer in the network.
	 */
    private int networkThreadPriority = 7;

	/**
	 * The Handshake Thread Priority
	 *
	 * The thread priority (1 i slowest, 10 is highest) of the threads used for peer handshake messaging. This is a
	 * secondary thread to exchange status messaging to a peer in the network.
	 */
	private int handshakeThreadPriority = 7;

	/**
	 * Pruning Thread Priority
	 *
	 * The thread priority (1 is lowest, 10 is highest) of the threads used for database pruning and trimming.
	 */
	private int pruningThreadPriority = 2;

	/**
	 * Sychronizer Thread Priority
	 *
	 * The thread priority (1 is lowest, 10 is highest) of the threads used for synchronizing with the others peers.
	 */
	private int synchronizerThreadPriority = 10;

	/**
	 * Archiving Pause
	 *
	 * In milliseconds
	 *
	 * The pause in between archiving blocks to allow other processes to execute.
	 */
	private long archivingPause = 3000;

	/**
	 * Enable Balance Recorder?
	 *
	 * True for balance recording, otherwise false.
	 */
	private boolean balanceRecorderEnabled = false;

	/**
	 * Balance Recorder Priority
	 *
	 * The thread priority (1 is lowest, 10 is highest) of the balance recorder thread, if enabled.
	 */
	private int balanceRecorderPriority = 1;

	/**
	 * Balance Recorder Frequency
	 *
	 * How often the balances will be recorded, if enabled, measured in minutes.
	 */
	private int balanceRecorderFrequency = 20;

	/**
	 * Balance Recorder Capacity
	 *
	 * The number of balance recorder ranges will be held in memory.
	 */
	private int balanceRecorderCapacity = 1000;

	/**
	 * Minimum Balance Recording
	 *
	 * The minimum recorded balance change in atomic native asset units (1/100000000 native asset)
	 */
    private long minimumBalanceRecording = 100000000;

	/**
	 * Top Balance Logging Limit
	 *
	 * When logging the number limit of top balance changes to show in the logs for any given block range.
	 */
	private long topBalanceLoggingLimit = 100;

	/**
	 * Balance Recorder Rollback Allowance
	 *
	 * If the balance recorder is enabled, it must protect its prior balances by this number of blocks in case of
	 * a blockchain rollback and reorganization.
	 */
	private int balanceRecorderRollbackAllowance = 100;

	/**
	 * Is Reward Recording Only
	 *
	 * Set true to only retain the recordings that cover reward distributions, otherwise set false.
	 */
    private boolean rewardRecordingOnly = true;

	/**
	 * Is The Connection Monitored?
	 *
	 * Is the database connection pooled monitored?
	 */
    private boolean connectionPoolMonitorEnabled = false;

	/**
	 * Buiild Arbitrary Resources Batch Size
	 *
	 * The number resources to batch per iteration when rebuilding.
	 */
	private int buildArbitraryResourcesBatchSize = 200;

	/**
	 * Arbitrary Indexing Priority
	 *
	 * The thread priority when indexing arbitrary resources.
	 */
    private int arbitraryIndexingPriority = 1;

	/**
	 * Arbitrary Indexing Frequency (In Minutes)
	 *
	 * The frequency at which the arbitrary indices are cached.
	 */
	private int arbitraryIndexingFrequency = 10;

    private boolean rebuildArbitraryResourceCacheTaskEnabled = false;

	/**
	 * Rebuild Arbitrary Resource Cache Task Delay (In Minutes)
	 *
	 * Waiting period before the first rebuild task is started.
	 */
	private int rebuildArbitraryResourceCacheTaskDelay = 300;

	/**
	 * Rebuild Arbitrary Resource Cache Task Period (In Hours)
	 *
	 * The frequency the arbitrary resource cache is rebuilt.
	 */
	private int rebuildArbitraryResourceCacheTaskPeriod = 24;

	/**
	 * Electrum Thread Count
	 *
	 * The number of threads ready to access Electrum servers for the supported foreign coins.
	 */
    private int electrumThreadCount = 12;

	/** Whether Electrum-compatible BTC-like chains may connect to plaintext TCP servers. */
	private boolean allowPlaintextElectrumServers = false;

	/**
	 * How ElectrumX SSL server certificates are trusted when a server carries no explicit pinned fingerprint.
	 * One of {@link org.qortium.crypto.ElectrumSSLSocketFactory.TrustMode} (STRICT, PINNED_ONLY, TOFU).
	 */
	private String electrumTlsTrustMode = "TOFU";

	/**
	 * Host Monitor Enabled
	 *
	 * The Host Monitor is a thread that runs in the background. It crawls through the QDN data directory to monitor
	 * what is in there. If set to false, then it will not run.
	 */
    private  boolean hostMonitorEnabled = false;

    // Domain mapping
	public static class ThreadLimit {
		private String messageType;
		private Integer limit;

		private ThreadLimit() { // makes JAXB happy; will never be invoked
		}

		private ThreadLimit(String messageType, Integer limit) {
			this.messageType = messageType;
			this.limit = limit;
		}

		public String getMessageType() {
			return messageType;
		}

		public void setMessageType(String messageType) {
			this.messageType = messageType;
		}

		public Integer getLimit() {
			return limit;
		}

		public void setLimit(Integer limit) {
			this.limit = limit;
		}

		@Override
		public boolean equals(Object other) {
			if (!(other instanceof ThreadLimit))
				return false;

			return this.messageType.equals(((ThreadLimit) other).getMessageType());
		}

		@Override
		public int hashCode() {
			return Objects.hash(messageType);
		}
	}


	// Domain mapping
	public static class DomainMap {
		/** Service name used when an entry omits {@code service}: the original websites-only behaviour. */
		public static final String DEFAULT_SERVICE = "WEBSITE";

		private String domain;
		private String name;
		/** QDN service name (e.g. {@code WEBSITE}, {@code APP}); defaults to {@link #DEFAULT_SERVICE}. */
		private String service = DEFAULT_SERVICE;
		/** Optional resource identifier; {@code null} means the default resource for service + name. */
		private String identifier = null;

		private DomainMap() { // makes JAXB happy; will never be invoked
		}

		public String getDomain() {
			return domain;
		}

		public void setDomain(String domain) {
			this.domain = domain;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		/** Upper-cased service name; never blank (missing/blank falls back to {@link #DEFAULT_SERVICE}). */
		public String getService() {
			if (this.service == null || this.service.isBlank())
				return DEFAULT_SERVICE;
			return this.service.trim().toUpperCase(Locale.ROOT);
		}

		public void setService(String service) {
			this.service = service;
		}

		/** Identifier, or {@code null} when absent/blank. */
		public String getIdentifier() {
			if (this.identifier == null || this.identifier.isBlank())
				return null;
			return this.identifier.trim();
		}

		public void setIdentifier(String identifier) {
			this.identifier = identifier;
		}
	}

	@XmlAccessorType(XmlAccessType.FIELD)
	public static class BitcoinyServerSettings {
		private boolean replaceDefaults;
		private List<BitcoinyServer> servers = new ArrayList<>();
		private List<BitcoinyServer> disabledServers = new ArrayList<>();

		public BitcoinyServerSettings() {
		}

		public BitcoinyServerSettings(BitcoinyServerSettings other) {
			if (other == null)
				return;

			this.replaceDefaults = other.replaceDefaults;
			this.servers = copyServers(other.servers);
			this.disabledServers = copyServers(other.disabledServers);
		}

		public boolean isReplaceDefaults() {
			return this.replaceDefaults;
		}

		public void setReplaceDefaults(boolean replaceDefaults) {
			this.replaceDefaults = replaceDefaults;
		}

		public List<BitcoinyServer> getServers() {
			return copyServers(this.servers);
		}

		public void setServers(List<BitcoinyServer> servers) {
			this.servers = copyServers(servers);
		}

		public List<BitcoinyServer> getDisabledServers() {
			return copyServers(this.disabledServers);
		}

		public void setDisabledServers(List<BitcoinyServer> disabledServers) {
			this.disabledServers = copyServers(disabledServers);
		}

		public boolean addServer(BitcoinyServer server) {
			int existingIndex = this.servers.indexOf(server);
			if (existingIndex >= 0) {
				BitcoinyServer existingServer = this.servers.get(existingIndex);
				if (Objects.equals(existingServer.getCertificateSha256Fingerprint(), server.getCertificateSha256Fingerprint()))
					return false;

				this.servers.set(existingIndex, server);
				return true;
			}

			return this.servers.add(server);
		}

		public boolean removeServer(BitcoinyServer server) {
			return this.servers.remove(server);
		}

		public boolean addDisabledServer(BitcoinyServer server) {
			if (this.disabledServers.contains(server))
				return false;

			return this.disabledServers.add(server);
		}

		public boolean removeDisabledServer(BitcoinyServer server) {
			return this.disabledServers.remove(server);
		}

		private static List<BitcoinyServer> copyServers(List<BitcoinyServer> servers) {
			List<BitcoinyServer> copy = new ArrayList<>();
			if (servers == null)
				return copy;

			for (BitcoinyServer server : servers)
				copy.add(new BitcoinyServer(server));

			return copy;
		}
	}

	@XmlAccessorType(XmlAccessType.FIELD)
	public static class BitcoinyServer {
		private String hostName;
		private int port;
		private String connectionType;
		@JsonInclude(JsonInclude.Include.NON_NULL)
		private String certificateSha256Fingerprint;

		public BitcoinyServer() {
		}

		public BitcoinyServer(String hostName, int port, String connectionType) {
			this(hostName, port, connectionType, null);
		}

		public BitcoinyServer(String hostName, int port, String connectionType, String certificateSha256Fingerprint) {
			this.hostName = hostName;
			this.port = port;
			this.connectionType = connectionType;
			this.certificateSha256Fingerprint = certificateSha256Fingerprint;
		}

		public BitcoinyServer(BitcoinyServer other) {
			if (other == null)
				return;

			this.hostName = other.hostName;
			this.port = other.port;
			this.connectionType = other.connectionType;
			this.certificateSha256Fingerprint = other.certificateSha256Fingerprint;
		}

		public static BitcoinyServer from(ChainableServer server) {
			String certificateSha256Fingerprint = server instanceof ElectrumX.Server
					? ((ElectrumX.Server) server).getCertificateSha256Fingerprint()
					: null;

			return normaliseBitcoinyServer(new BitcoinyServer(
					server.getHostName(),
					server.getPort(),
					server.getConnectionType().name(),
					certificateSha256Fingerprint));
		}

		public String getHostName() {
			return this.hostName;
		}

		public void setHostName(String hostName) {
			this.hostName = hostName;
		}

		public int getPort() {
			return this.port;
		}

		public void setPort(int port) {
			this.port = port;
		}

		public String getConnectionType() {
			return this.connectionType;
		}

		public void setConnectionType(String connectionType) {
			this.connectionType = connectionType;
		}

		public String getCertificateSha256Fingerprint() {
			return this.certificateSha256Fingerprint;
		}

		public void setCertificateSha256Fingerprint(String certificateSha256Fingerprint) {
			this.certificateSha256Fingerprint = certificateSha256Fingerprint;
		}

		@Override
		public boolean equals(Object other) {
			if (this == other)
				return true;

			if (!(other instanceof BitcoinyServer))
				return false;

			BitcoinyServer otherServer = (BitcoinyServer) other;
			return this.port == otherServer.port
					&& Objects.equals(this.hostName, otherServer.hostName)
					&& Objects.equals(this.connectionType, otherServer.connectionType);
		}

		@Override
		public int hashCode() {
			return Objects.hash(this.hostName, this.port, this.connectionType);
		}
	}

	// Constructors

	private Settings() {
	}

	// Other methods

	private enum WritableSettingType {
		BOOLEAN,
		INTEGER,
		LONG,
		STRING,
		PEER_VERSION,
		AUTO_UPDATE_MODE,
		STRING_ARRAY,
		STRING_MAP,
		BOOLEAN_MAP,
		BITCOINY_SERVERS,
		PIRATE_CHAIN_NET,
		STORAGE_POLICY,
		ALLOWED_TRANSPORTS
	}

	@XmlTransient
	private static class WritableSetting {
		private final WritableSettingType type;
		private final boolean restartRequired;

		private WritableSetting(WritableSettingType type, boolean restartRequired) {
			this.type = type;
			this.restartRequired = restartRequired;
		}
	}

	@XmlAccessorType(XmlAccessType.FIELD)
	public static class SettingsUpdateResult {
		public boolean saved;
		public String settingsPath;
		public List<String> updated = new ArrayList<>();
		public List<String> removed = new ArrayList<>();
		public List<String> applied = new ArrayList<>();
		public List<String> restartRequired = new ArrayList<>();

		public SettingsUpdateResult() {
		}
	}

	@XmlAccessorType(XmlAccessType.FIELD)
	public static class WritableSettingMetadata {
		public String type;
		public boolean restartRequired;

		public WritableSettingMetadata() {
		}

		private WritableSettingMetadata(WritableSetting writableSetting) {
			this.type = writableSetting.type.name();
			this.restartRequired = writableSetting.restartRequired;
		}
	}

	@XmlAccessorType(XmlAccessType.FIELD)
	public static class SettingsMetadata {
		public String settingsPath;
		public Map<String, WritableSettingMetadata> writable = new LinkedHashMap<>();
		public List<String> pendingRestart = new ArrayList<>();
		public boolean fileDiffersFromRuntime;
		public List<String> fileChanged = new ArrayList<>();
		public int effectiveMaxDataPeerIdleTime;
		public String dataPeerIdleSettingSource;
		@JsonInclude(JsonInclude.Include.NON_NULL)
		public String fileComparisonError;

		public SettingsMetadata() {
		}
	}

	private static Map<String, WritableSetting> buildWritableSettings() {
		Map<String, WritableSetting> settings = new LinkedHashMap<>();

		settings.put("wallets", new WritableSetting(WritableSettingType.BOOLEAN_MAP, true));
		settings.put("bitcoinyNetworks", new WritableSetting(WritableSettingType.STRING_MAP, true));
		settings.put("bitcoinyServers", new WritableSetting(WritableSettingType.BITCOINY_SERVERS, true));
		settings.put("allowPlaintextElectrumServers", new WritableSetting(WritableSettingType.BOOLEAN, true));
		settings.put("pirateChainNet", new WritableSetting(WritableSettingType.PIRATE_CHAIN_NET, true));
		settings.put("autoUpdateMode", new WritableSetting(WritableSettingType.AUTO_UPDATE_MODE, true));
		settings.put("autoRestartEnabled", new WritableSetting(WritableSettingType.BOOLEAN, false));
		settings.put("qdnEnabled", new WritableSetting(WritableSettingType.BOOLEAN, true));
		settings.put("allowedTransports", new WritableSetting(WritableSettingType.ALLOWED_TRANSPORTS, true)); // changes binding/advertisement -> restart
		settings.put("uPnPEnabled", new WritableSetting(WritableSettingType.BOOLEAN, true)); // only read during Network/NetworkData start() -> restart
		settings.put("listenPort", new WritableSetting(WritableSettingType.INTEGER, true));
		settings.put("listenDataPort", new WritableSetting(WritableSettingType.INTEGER, true));
		settings.put("maxPeers", new WritableSetting(WritableSettingType.INTEGER, true));
		settings.put("maxDataPeers", new WritableSetting(WritableSettingType.INTEGER, true));
		settings.put("minOutboundPeers", new WritableSetting(WritableSettingType.INTEGER, true));
		settings.put("minBlockchainPeers", new WritableSetting(WritableSettingType.INTEGER, false));
		settings.put("minDataPeers", new WritableSetting(WritableSettingType.INTEGER, false));
		settings.put("maxDataPeerIdleTime", new WritableSetting(WritableSettingType.INTEGER, false));
		settings.put("apiKeyRemoteAccessEnabled", new WritableSetting(WritableSettingType.BOOLEAN, false));
		settings.put("publicApiWriteMaxBodySize", new WritableSetting(WritableSettingType.LONG, false));
		settings.put("publicApiBuilderRequestsPerMinute", new WritableSetting(WritableSettingType.INTEGER, false));
		settings.put("publicApiBuilderRateLimitBurst", new WritableSetting(WritableSettingType.INTEGER, false));
		settings.put("publicApiBuilderMaxConcurrentRequests", new WritableSetting(WritableSettingType.INTEGER, false));
		settings.put("publicChatReadRequestsPerMinute", new WritableSetting(WritableSettingType.INTEGER, false));
		settings.put("publicChatReadRateLimitBurst", new WritableSetting(WritableSettingType.INTEGER, false));
		settings.put("publicChatReadMaxConcurrentRequests", new WritableSetting(WritableSettingType.INTEGER, false));
		settings.put("publicApiProcessRequestsPerMinute", new WritableSetting(WritableSettingType.INTEGER, false));
		settings.put("publicApiProcessRateLimitBurst", new WritableSetting(WritableSettingType.INTEGER, false));
		settings.put("publicApiProcessMaxConcurrentRequests", new WritableSetting(WritableSettingType.INTEGER, false));
		settings.put("publicQdnApiMaxConcurrentRequests", new WritableSetting(WritableSettingType.INTEGER, false));
		settings.put("minPeerVersion", new WritableSetting(WritableSettingType.PEER_VERSION, true));
		settings.put("allowConnectionsWithOlderPeerVersions", new WritableSetting(WritableSettingType.BOOLEAN, true));
		settings.put("hsqldbCacheRows", new WritableSetting(WritableSettingType.INTEGER, true));
		settings.put("hsqldbCacheSize", new WritableSetting(WritableSettingType.INTEGER, true));
		settings.put("i2pSamHost", new WritableSetting(WritableSettingType.STRING, true));
		settings.put("i2pSamPort", new WritableSetting(WritableSettingType.INTEGER, true));
		settings.put("i2pChainKeyFile", new WritableSetting(WritableSettingType.STRING, true));
		settings.put("i2pDataKeyFile", new WritableSetting(WritableSettingType.STRING, true));
		settings.put("i2pEmbeddedRouter", new WritableSetting(WritableSettingType.BOOLEAN, true));
		settings.put("recordPeerExchange", new WritableSetting(WritableSettingType.BOOLEAN, true));
		settings.put("storagePolicy", new WritableSetting(WritableSettingType.STORAGE_POLICY, false));
		settings.put("maxStorageCapacity", new WritableSetting(WritableSettingType.LONG, false));
		settings.put("qdnPublishMaxSize", new WritableSetting(WritableSettingType.LONG, false));
		settings.put("publicQdnPublishMaxSize", new WritableSetting(WritableSettingType.LONG, false));
		settings.put("publicQdnPublishChunkMaxSize", new WritableSetting(WritableSettingType.LONG, false));
		settings.put("publicQdnPublishChunkSessionLimit", new WritableSetting(WritableSettingType.INTEGER, false));
		settings.put("qdnPushOnPublishEnabled", new WritableSetting(WritableSettingType.BOOLEAN, false));
		settings.put("publicDataEnabled", new WritableSetting(WritableSettingType.BOOLEAN, false));
		settings.put("privateDataEnabled", new WritableSetting(WritableSettingType.BOOLEAN, false));
		settings.put("apiDocumentationEnabled", new WritableSetting(WritableSettingType.BOOLEAN, true));
		settings.put("apiLoggingEnabled", new WritableSetting(WritableSettingType.BOOLEAN, false));
		settings.put("devProxyEnabled", new WritableSetting(WritableSettingType.BOOLEAN, false));
		settings.put("devProxyUnsafeEvalEnabled", new WritableSetting(WritableSettingType.BOOLEAN, false));
		settings.put("tradebotSystrayEnabled", new WritableSetting(WritableSettingType.BOOLEAN, false));
		settings.put("chatMessageRetentionPeriod", new WritableSetting(WritableSettingType.LONG, false));

		return Collections.unmodifiableMap(settings);
	}

	public static synchronized Settings getInstance() {
		if (instance == null)
			fileInstance(SETTINGS_FILENAME);

		return instance;
	}

	public static synchronized Settings getLoadedInstance() {
		return instance;
	}

	/**
	 * Parse settings from given file.
	 * <p>
	 * Throws <tt>RuntimeException</tt> with <tt>UnmarshalException</tt> as cause if settings file could not be parsed.
	 * <p>
	 * We use <tt>RuntimeException</tt> because it can be caught first caller of {@link #getInstance()} above,
	 * but it's not necessary to surround later {@link #getInstance()} calls
	 * with <tt>try-catch</tt> as they should be read-only.
	 *
	 * @param filename
	 * @throws RuntimeException with UnmarshalException as cause if settings file could not be parsed
	 * @throws RuntimeException with FileNotFoundException as cause if settings file could not be found/opened
	 * @throws RuntimeException with JAXBException as cause if some unexpected JAXB-related error occurred
	 * @throws RuntimeException with IOException as cause if some unexpected I/O-related error occurred
	 */
	public static synchronized void fileInstance(String filename) {
		Settings settings = null;
		String path = "";
		Path settingsPath = null;

		do {
			settingsPath = resolveSettingsPath(path, filename);
			LOGGER.info(String.format("Using settings file: %s", settingsPath));

			settings = unmarshalSettings(settingsPath);

			if (settings.userPath != null) {
				// Adjust filename and go round again
				path = settings.userPath;

				// Add trailing directory separator if needed
				if (!path.endsWith(File.separator))
					path += File.separator;
			}
		} while (settings.userPath != null);

		settings = prepareLoadedSettings(settings, path);
		if (settings.uPnPConfirmedFor != null) {
			try {
				LinkedHashMap<String, Object> raw = readSettingsMap(settingsPath);
				settings.verifyPortConfirmation(settingsPath, raw);
				// Direct JAR launches bypass MergeSettings. Retire a stale local grant
				// after a manual reset, disable or port edit, before it can be reused.
				if (!settings.upnpConfirmed && raw.containsKey("uPnPConfirmedFor")) {
					Path target = settingsPath.toRealPath();
					raw.remove("uPnPConfirmedFor");
					Path temp = writeTempSettings(target, raw);
					try {
						replaceSettingsFile(temp, target);
					} finally {
						Files.deleteIfExists(temp);
					}
				}
			} catch (IOException e) {
				throw new IllegalStateException("Cannot verify local UPnP confirmation", e);
			}
		}

		// Successfully read settings now in effect
		instance = settings;
		activeSettingsPath = settingsPath.toAbsolutePath().normalize();
		pendingRestartSettings.clear();

		// Now read blockchain config
		BlockChain.fileInstance(settings.getUserPath(), settings.getBlockchainConfig());
	}

	private static Unmarshaller createUnmarshaller() {
		try {
			// Create JAXB context aware of Settings
			JAXBContext jc = JAXBContextFactory.createContext(new Class[] {
				Settings.class
			}, null);

			// Create unmarshaller
			Unmarshaller unmarshaller = jc.createUnmarshaller();

			// Set the unmarshaller media type to JSON
			unmarshaller.setProperty(UnmarshallerProperties.MEDIA_TYPE, "application/json");

			// Tell unmarshaller that there's no JSON root element in the JSON input
			unmarshaller.setProperty(UnmarshallerProperties.JSON_INCLUDE_ROOT, false);

			return unmarshaller;
		} catch (JAXBException e) {
			String message = "Failed to setup unmarshaller to process settings file";
			LOGGER.error(message, e);
			throw new RuntimeException(message, e);
		}
	}

	private static Path resolveSettingsPath(String path, String filename) {
		Path filenamePath = Paths.get(filename);
		if (path == null || path.isEmpty())
			return filenamePath;

		return Paths.get(path).resolve(filenamePath.getFileName());
	}

	private static Settings unmarshalSettings(Path settingsPath) {
		Unmarshaller unmarshaller = createUnmarshaller();

		// Create the StreamSource by creating Reader to the JSON input
		try (Reader settingsReader = new FileReader(settingsPath.toFile())) {
			StreamSource json = new StreamSource(settingsReader);

			// Attempt to unmarshal JSON stream to Settings
			return unmarshaller.unmarshal(json, Settings.class).getValue();
		} catch (FileNotFoundException e) {
			String message = "Settings file not found: " + settingsPath;
			LOGGER.error(message, e);
			throw new RuntimeException(message, e);
		} catch (UnmarshalException e) {
			Throwable linkedException = e.getLinkedException();
			if (linkedException instanceof XMLMarshalException) {
				String message = ((XMLMarshalException) linkedException).getInternalException().getLocalizedMessage();
				LOGGER.error(message);
				throw new RuntimeException(message, e);
			}

			String message = "Failed to parse settings file";
			LOGGER.error(message, e);
			throw new RuntimeException(message, e);
		} catch (JAXBException e) {
			String message = "Unexpected JAXB issue while processing settings file";
			LOGGER.error(message, e);
			throw new RuntimeException(message, e);
		} catch (IOException e) {
			String message = "Unexpected I/O issue while processing settings file";
			LOGGER.error(message, e);
			throw new RuntimeException(message, e);
		}
	}

	private static Settings prepareLoadedSettings(Settings settings, String userPath) {
		// Set some additional defaults if needed
		settings.setAdditionalDefaults();

		// Validate settings
		settings.validate();

		// Minor fix-up
		settings.userPath = userPath;

		return settings;
	}

	/** Bind the record to the resolved local profile and exact TCP pair, including custom ports.
	 * This is a scope identifier, not authentication. Editing the settings file requires local trust. */
	private String portScope(Path file) {
		String location = file.toAbsolutePath().normalize().toString();
		return "tcp-v1:" + UUID.nameUUIDFromBytes(location.getBytes(StandardCharsets.UTF_8))
				+ ":" + getListenPort() + ":" + getQDNListenPort();
	}

	private void verifyPortConfirmation(Path file, Map<String, Object> raw) {
		upnpConfirmed = uPnPEnabled && Boolean.TRUE.equals(raw.get("uPnPEnabled"))
				&& portScope(file).equals(uPnPConfirmedFor);
	}

	/** Both listener startup paths must use this gate, including direct JAR launches. */
	public boolean shouldMapPorts() {
		return uPnPEnabled && upnpConfirmed && isIPAllowed();
	}

	public static synchronized UpnpReview reviewPortMapping() {
		Settings settings = getInstance();
		boolean restart = !Collections.disjoint(pendingRestartSettings,
				List.of("uPnPEnabled", "allowedTransports", "listenPort", "listenDataPort"));
		return new UpnpReview(settings, settings.upnpReviewId, settings.upnpConfirmed, restart);
	}

	/** An ordinary preference write, even true, can never create this separate authorization. */
	public static synchronized SettingsUpdateResult decidePortMapping(String json) throws IOException {
		Settings settings = getInstance();
		Map<String, Object> request = parseSettingsPatch(json);
		if (request == null || !request.keySet().equals(Set.of("reviewId", "decision", "peerPort", "dataPort"))
				|| !settings.upnpReviewId.equals(request.get("reviewId"))
				|| !Integer.valueOf(settings.getListenPort()).equals(request.get("peerPort"))
				|| !Integer.valueOf(settings.getQDNListenPort()).equals(request.get("dataPort")))
			throw new IllegalArgumentException("Review the current Core profile and both TCP ports first");

		boolean confirm = "confirm".equals(request.get("decision"));
		if (!confirm && !"disable".equals(request.get("decision")))
			throw new IllegalArgumentException("Choose confirm or disable");
		if (confirm && !settings.isIPAllowed())
			throw new IllegalArgumentException("Direct IP is disabled");
		return savePatch("{\"uPnPEnabled\":" + confirm + "}", confirm, true);
	}

	public static synchronized SettingsUpdateResult updateAndSave(String patchJson) throws IOException {
		return savePatch(patchJson, false, false);
	}

	private static SettingsUpdateResult savePatch(String patchJson, boolean confirmPorts, boolean reviewed) throws IOException {
		Settings settings = getInstance();
		if (activeSettingsPath == null)
			throw new IllegalStateException("Active settings file is unknown");

		LinkedHashMap<String, Object> patch = parseSettingsPatch(patchJson);
		SettingsUpdateResult result = new SettingsUpdateResult();
		result.settingsPath = activeSettingsPath.toString();

		if (patch.isEmpty())
			return result;

		LinkedHashMap<String, Object> mergedSettings = readSettingsMap(activeSettingsPath);
		if (reviewed) {
			Settings disk = prepareLoadedSettings(unmarshalSettings(activeSettingsPath), settings.userPath);
			disk.verifyPortConfirmation(activeSettingsPath, mergedSettings);
			if (mergedSettings.get("userPath") != null || disk.getListenPort() != settings.getListenPort()
					|| disk.getQDNListenPort() != settings.getQDNListenPort()
					|| disk.isIPAllowed() != settings.isIPAllowed() || disk.uPnPEnabled != settings.uPnPEnabled
					|| disk.upnpConfirmed != settings.upnpConfirmed)
				throw new IllegalArgumentException("Core settings changed. Reload before reviewing UPnP.");
		}
		boolean hadExplicitPreference = Boolean.TRUE.equals(mergedSettings.get("uPnPEnabled"));
		LinkedHashSet<String> updated = new LinkedHashSet<>();
		LinkedHashSet<String> removed = new LinkedHashSet<>();
		LinkedHashSet<String> restartRequired = new LinkedHashSet<>();

		for (Map.Entry<String, Object> entry : patch.entrySet()) {
			String settingName = entry.getKey();
			WritableSetting writableSetting = WRITABLE_SETTINGS.get(settingName);
			if (writableSetting == null)
				throw new IllegalArgumentException("Setting is not writable: " + settingName);

			Object value = entry.getValue();
			if (value == null) {
				mergedSettings.remove(settingName);
				removed.add(settingName);
			} else {
				value = validateWritableSettingValue(settingName, writableSetting, value);
				mergedSettings.put(settingName, value);
				updated.add(settingName);
			}

			if (writableSetting.restartRequired)
				restartRequired.add(settingName);
		}

		if (confirmPorts) {
			mergedSettings.put("uPnPConfirmedFor", settings.portScope(activeSettingsPath));
		} else if (!hadExplicitPreference || !Boolean.TRUE.equals(mergedSettings.get("uPnPEnabled"))
				|| (patch.containsKey("listenPort") && !Objects.equals(patch.get("listenPort"), settings.getListenPort()))
				|| (patch.containsKey("listenDataPort") && !Objects.equals(patch.get("listenDataPort"), settings.getQDNListenPort()))) {
			mergedSettings.remove("uPnPConfirmedFor");
		}

		// Writing the clear setting name is also the explicit migration action.
		if (patch.containsKey("maxDataPeerIdleTime")
				&& mergedSettings.remove("maxDataPeerConnectionTime") != null)
			removed.add("maxDataPeerConnectionTime");

		Path tempSettingsPath = writeTempSettings(activeSettingsPath, mergedSettings);
		try {
			Settings validatedSettings;
			try {
				validatedSettings = prepareLoadedSettings(unmarshalSettings(tempSettingsPath), settings.userPath);
			} catch (RuntimeException e) {
				throw new IllegalArgumentException("Invalid settings patch: " + e.getMessage(), e);
			}

			validatedSettings.verifyPortConfirmation(activeSettingsPath, mergedSettings);
			replaceSettingsFile(tempSettingsPath, activeSettingsPath);
			tempSettingsPath = null;

			instance = validatedSettings;

			result.saved = true;
			result.updated = new ArrayList<>(updated);
			result.removed = new ArrayList<>(removed);
			result.restartRequired = new ArrayList<>(restartRequired);
			pendingRestartSettings.addAll(restartRequired);

			LinkedHashSet<String> applied = new LinkedHashSet<>();
			applied.addAll(updated);
			applied.addAll(removed);
			applied.removeAll(restartRequired);
			result.applied = new ArrayList<>(applied);

			return result;
		} finally {
			if (tempSettingsPath != null)
				Files.deleteIfExists(tempSettingsPath);
		}
	}

	public static synchronized String ensureGeneratedSslKeystorePassword() throws IOException {
		Settings settings = getInstance();
		if (!settings.isUsingDefaultSslKeystorePassword())
			return settings.getSslKeystorePassword();

		String generatedPassword = generateSslKeystorePassword();
		if (activeSettingsPath == null) {
			LOGGER.warn("Generated an API SSL keystore password in memory because the active settings file is unknown");
			settings.sslKeystorePassword = generatedPassword;
			return generatedPassword;
		}

		LinkedHashMap<String, Object> mergedSettings = readSettingsMap(activeSettingsPath);
		mergedSettings.put("sslKeystorePassword", generatedPassword);

		Path tempSettingsPath = writeTempSettings(activeSettingsPath, mergedSettings);
		try {
			Settings validatedSettings = prepareLoadedSettings(unmarshalSettings(tempSettingsPath), settings.userPath);
			validatedSettings.verifyPortConfirmation(activeSettingsPath, mergedSettings);
			replaceSettingsFile(tempSettingsPath, activeSettingsPath);
			tempSettingsPath = null;

			instance = validatedSettings;
			LOGGER.info("Generated and saved a random API SSL keystore password");
			return generatedPassword;
		} finally {
			if (tempSettingsPath != null)
				Files.deleteIfExists(tempSettingsPath);
		}
	}

	private boolean isUsingDefaultSslKeystorePassword() {
		return DEFAULT_SSL_KEYSTORE_PASSWORD.equals(this.sslKeystorePassword);
	}

	private static String generateSslKeystorePassword() {
		byte[] passwordBytes = new byte[GENERATED_SSL_KEYSTORE_PASSWORD_BYTES];
		SECURE_RANDOM.nextBytes(passwordBytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(passwordBytes);
	}

	public static synchronized SettingsUpdateResult updateBitcoinyServersAndSave(Map<String, Map<String, BitcoinyServerSettings>> bitcoinyServers) throws IOException {
		LinkedHashMap<String, Object> patch = new LinkedHashMap<>();
		patch.put("bitcoinyServers", normaliseBitcoinyServersMap(bitcoinyServers));
		return updateAndSave(SETTINGS_JSON_MAPPER.writeValueAsString(patch));
	}

	public static Path getActiveSettingsPath() {
		return activeSettingsPath;
	}

	public static synchronized SettingsMetadata getMetadata() {
		Settings settings = getInstance();
		SettingsMetadata metadata = new SettingsMetadata();
		metadata.settingsPath = activeSettingsPath == null ? null : activeSettingsPath.toString();
		metadata.writable = getWritableSettingsMetadata();
		metadata.pendingRestart = new ArrayList<>(pendingRestartSettings);
		metadata.effectiveMaxDataPeerIdleTime = settings.getMaxDataPeerIdleTime();
		metadata.dataPeerIdleSettingSource = settings.getDataPeerIdleSettingSource();

		try {
			metadata.fileChanged = getFileChangedSettings(settings);
			metadata.fileDiffersFromRuntime = !metadata.fileChanged.isEmpty();
		} catch (RuntimeException | IOException e) {
			metadata.fileComparisonError = e.getMessage();
		}

		return metadata;
	}

	private static Map<String, WritableSettingMetadata> getWritableSettingsMetadata() {
		Map<String, WritableSettingMetadata> writable = new LinkedHashMap<>();
		for (Map.Entry<String, WritableSetting> entry : WRITABLE_SETTINGS.entrySet())
			writable.put(entry.getKey(), new WritableSettingMetadata(entry.getValue()));

		return writable;
	}

	private static List<String> getFileChangedSettings(Settings runtimeSettings) throws IOException {
		if (activeSettingsPath == null)
			return new ArrayList<>();

		Settings fileSettings = prepareLoadedSettings(unmarshalSettings(activeSettingsPath), runtimeSettings.userPath);
		List<String> changed = new ArrayList<>();

		for (String settingName : WRITABLE_SETTINGS.keySet()) {
			Object runtimeValue = getComparableSettingValue(runtimeSettings, settingName);
			Object fileValue = getComparableSettingValue(fileSettings, settingName);
			if (!Objects.equals(runtimeValue, fileValue))
				changed.add(settingName);
		}

		return changed;
	}

	private static Object getComparableSettingValue(Settings settings, String settingName) {
		try {
			Field field = Settings.class.getDeclaredField(settingName);
			field.setAccessible(true);
			Object value = field.get(settings);
			return SETTINGS_JSON_MAPPER.convertValue(value, Object.class);
		} catch (NoSuchFieldException | IllegalAccessException e) {
			throw new IllegalStateException("Unable to compare setting: " + settingName, e);
		}
	}

	private static LinkedHashMap<String, Object> parseSettingsPatch(String patchJson) {
		if (patchJson == null || patchJson.trim().isEmpty())
			throw new IllegalArgumentException("Settings patch is empty");

		try {
			return SETTINGS_JSON_MAPPER.readValue(patchJson, SETTINGS_MAP_TYPE);
		} catch (IOException e) {
			throw new IllegalArgumentException("Settings patch must be a JSON object", e);
		}
	}

	private static LinkedHashMap<String, Object> readSettingsMap(Path settingsPath) throws IOException {
		byte[] settingsBytes = Files.readAllBytes(settingsPath);
		if (settingsBytes.length == 0)
			return new LinkedHashMap<>();

		return SETTINGS_JSON_MAPPER.readValue(settingsBytes, SETTINGS_MAP_TYPE);
	}

	private static Object validateWritableSettingValue(String settingName, WritableSetting writableSetting, Object value) {
		switch (writableSetting.type) {
			case BOOLEAN:
				if (!(value instanceof Boolean))
					throw new IllegalArgumentException("Setting must be a boolean: " + settingName);
				return value;

			case INTEGER:
				return validateIntegerSetting(settingName, value);

			case LONG:
				return validateLongSetting(settingName, value);

			case STRING:
				if (!(value instanceof String))
					throw new IllegalArgumentException("Setting must be a string: " + settingName);
				return value;

			case PEER_VERSION:
				return validatePeerVersionSetting(settingName, value);

			case AUTO_UPDATE_MODE:
				if (!(value instanceof String))
					throw new IllegalArgumentException("Setting must be an auto-update mode name: " + settingName);
				return AutoUpdateMode.valueOf(((String) value).trim().toUpperCase(Locale.ROOT)).name();

			case STRING_ARRAY:
				validateStringArraySetting(settingName, value);
				return value;

			case STRING_MAP:
				validateMapSetting(settingName, value, String.class);
				return value;

			case BOOLEAN_MAP:
				validateMapSetting(settingName, value, Boolean.class);
				return value;

			case BITCOINY_SERVERS:
				return validateBitcoinyServersSetting(settingName, value);

			case PIRATE_CHAIN_NET:
				if (!(value instanceof String))
					throw new IllegalArgumentException("Setting must be a PirateChain network name: " + settingName);
				PirateChainNet.valueOf((String) value);
				return value;

			case STORAGE_POLICY:
				if (!(value instanceof String))
					throw new IllegalArgumentException("Setting must be a storage policy name: " + settingName);
				StoragePolicy.valueOf((String) value);
				return value;

			case ALLOWED_TRANSPORTS:
				return validateAllowedTransportsSetting(settingName, value);

			default:
				throw new IllegalArgumentException("Unsupported writable setting type: " + writableSetting.type);
		}
	}

	private static int validateIntegerSetting(String settingName, Object value) {
		long longValue = validateLongSetting(settingName, value);
		if (longValue < Integer.MIN_VALUE || longValue > Integer.MAX_VALUE)
			throw new IllegalArgumentException("Setting integer is out of range: " + settingName);
		return (int) longValue;
	}

	private static long validateLongSetting(String settingName, Object value) {
		if (value instanceof Integer || value instanceof Long || value instanceof Short || value instanceof Byte)
			return ((Number) value).longValue();

		if (value instanceof BigInteger) {
			try {
				return ((BigInteger) value).longValueExact();
			} catch (ArithmeticException e) {
				throw new IllegalArgumentException("Setting integer is out of range: " + settingName, e);
			}
		}

		if (value instanceof BigDecimal) {
			try {
				return ((BigDecimal) value).toBigIntegerExact().longValueExact();
			} catch (ArithmeticException e) {
				throw new IllegalArgumentException("Setting must be an integer: " + settingName, e);
			}
		}

		if (value instanceof Number)
			throw new IllegalArgumentException("Setting must be an integer: " + settingName);

		throw new IllegalArgumentException("Setting must be an integer: " + settingName);
	}

	private static String validatePeerVersionSetting(String settingName, Object value) {
		if (!(value instanceof String))
			throw new IllegalArgumentException("Setting must be a peer version string: " + settingName);

		String version = ((String) value).trim();
		String[] parts = version.split("\\.", -1);
		if (parts.length != 3)
			throw new IllegalArgumentException("Setting must be a semantic peer version: " + settingName);

		for (String part : parts) {
			if (!part.matches("\\d+"))
				throw new IllegalArgumentException("Setting must be a semantic peer version: " + settingName);

			long number;
			try {
				number = Long.parseLong(part);
			} catch (NumberFormatException e) {
				throw new IllegalArgumentException("Setting peer version component is out of range: " + settingName, e);
			}

			if (number > Short.MAX_VALUE)
				throw new IllegalArgumentException("Setting peer version component is out of range: " + settingName);
		}

		return version;
	}

	private static void validateStringArraySetting(String settingName, Object value) {
		if (!(value instanceof List<?>))
			throw new IllegalArgumentException("Setting must be a string array: " + settingName);

		for (Object entry : (List<?>) value) {
			if (!(entry instanceof String))
				throw new IllegalArgumentException("Setting array must contain strings only: " + settingName);
		}
	}

	/** Validates/normalises the writable {@code allowedTransports} list into canonical uppercase transport names. */
	private static Object validateAllowedTransportsSetting(String settingName, Object value) {
		if (!(value instanceof List<?>) || ((List<?>) value).isEmpty())
			throw new IllegalArgumentException("Setting must be a non-empty array of transports ("
					+ EnumUtils.getNames(Transport.class, ", ") + "): " + settingName);

		List<String> normalized = new ArrayList<>();
		for (Object entry : (List<?>) value) {
			if (!(entry instanceof String))
				throw new IllegalArgumentException("Setting array must contain transport names only: " + settingName);
			String name;
			try {
				name = Transport.valueOf(((String) entry).trim().toUpperCase(Locale.ROOT)).name();
			} catch (IllegalArgumentException e) {
				throw new IllegalArgumentException(settingName + " must contain only: "
						+ EnumUtils.getNames(Transport.class, ", "));
			}
			if (normalized.contains(name))
				throw new IllegalArgumentException(settingName + " must not contain duplicate transports: " + name);
			normalized.add(name);
		}
		return normalized;
	}

	private static void validateMapSetting(String settingName, Object value, Class<?> valueClass) {
		if (!(value instanceof Map<?, ?>))
			throw new IllegalArgumentException("Setting must be an object: " + settingName);

		for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
			if (!(entry.getKey() instanceof String) || !valueClass.isInstance(entry.getValue()))
				throw new IllegalArgumentException(String.format("Setting object must contain string keys and %s values only: %s",
						valueClass.getSimpleName(), settingName));
		}
	}

	private static Object validateBitcoinyServersSetting(String settingName, Object value) {
		if (!(value instanceof Map<?, ?>))
			throw new IllegalArgumentException("Setting must be an object: " + settingName);

		try {
			LinkedHashMap<String, LinkedHashMap<String, BitcoinyServerSettings>> parsed = SETTINGS_JSON_MAPPER.convertValue(value, BITCOINY_SERVERS_MAP_TYPE);
			Map<String, Map<String, BitcoinyServerSettings>> normalised = normaliseBitcoinyServersMap(parsed);
			return SETTINGS_JSON_MAPPER.convertValue(normalised, Object.class);
		} catch (RuntimeException e) {
			throw new IllegalArgumentException("Invalid bitcoinyServers setting: " + e.getMessage(), e);
		}
	}

	private static Path writeTempSettings(Path settingsPath, LinkedHashMap<String, Object> settings) throws IOException {
		Path absoluteSettingsPath = settingsPath.toAbsolutePath().normalize();
		Path settingsDirectory = absoluteSettingsPath.getParent();
		if (settingsDirectory == null)
			settingsDirectory = Paths.get("").toAbsolutePath();

		Path tempSettingsPath = Files.createTempFile(settingsDirectory, "settings-", ".tmp");
		String json = SETTINGS_JSON_MAPPER.writeValueAsString(settings) + System.lineSeparator();
		Files.write(tempSettingsPath, json.getBytes(StandardCharsets.UTF_8));
		return tempSettingsPath;
	}

	private static void replaceSettingsFile(Path source, Path target) throws IOException {
		try {
			Files.move(source, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
		} catch (AtomicMoveNotSupportedException e) {
			Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
		}
	}

	/**
	 * Domain-map entries are only consulted per request, so a typo (unknown service, blank name) would
	 * otherwise surface as a 404 on a live vanity host rather than at startup. Validate them here.
	 */
	private void validateDomainMapSettings() {
		if (this.domainMap != null) {
			for (DomainMap dMap : this.domainMap) {
				if (dMap == null || dMap.getDomain() == null || dMap.getDomain().isBlank())
					throwValidationError("domainMap entries must have a domain");

				if (dMap.getName() == null || dMap.getName().isBlank())
					throwValidationError(String.format("domainMap entry for %s must have a name", dMap.getDomain()));

				try {
					org.qortium.arbitrary.misc.Service.valueOf(dMap.getService());
				} catch (IllegalArgumentException e) {
					throwValidationError(String.format("domainMap entry for %s has unknown service %s",
							dMap.getDomain(), dMap.getService()));
				}
			}
		}

		if (this.domainMapGatewayUrl != null) {
			String trimmed = this.domainMapGatewayUrl.trim();
			// Drop trailing slashes so "https://host/" and "https://host" configure the same origin
			while (trimmed.endsWith("/"))
				trimmed = trimmed.substring(0, trimmed.length() - 1);

			java.net.URI uri;
			try {
				uri = new java.net.URI(trimmed);
			} catch (java.net.URISyntaxException e) {
				uri = null;
			}
			boolean isOrigin = uri != null
					&& ("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
					&& uri.getHost() != null && !uri.getHost().isBlank()
					&& (uri.getRawPath() == null || uri.getRawPath().isEmpty())
					&& uri.getRawQuery() == null && uri.getRawFragment() == null && uri.getRawUserInfo() == null;
			if (trimmed.isEmpty() || !isOrigin)
				throwValidationError("domainMapGatewayUrl must be an http(s) origin such as https://qdn.example, with no path");

			this.domainMapGatewayUrl = trimmed;
		}
	}

	public static void throwValidationError(String message) {
		throw new RuntimeException(message, new UnmarshalException(message));
	}

	private void validate() {
		validateQdnRetainedSignatures();
		normaliseBitcoinyNetworks();
		normaliseBitcoinyServers();
		if (Boolean.TRUE.equals(this.bootstrap) || (this.bootstrapHosts != null && this.bootstrapHosts.length > 0)
				|| Boolean.TRUE.equals(this.archiveFastReplayOnlyWhenBootstrapDisabled))
			LOGGER.warn("Hosted whole-database bootstrap settings are retired and ignored; checkpoint-anchored peer archive fast-sync remains available");
		this.bootstrap = false;
		this.bootstrapHosts = new String[0];
		this.archiveFastReplayOnlyWhenBootstrapDisabled = false;
		if (Boolean.TRUE.equals(this.recoveryWatchdogEnabled)
				|| Boolean.TRUE.equals(this.developmentPeerClaimOrphaningEnabled))
			LOGGER.warn("Peer-claim orphaning settings are retired and ignored; synchronization never discards confirmed blocks based only on peer claims");
		// Validation goes here
		if (this.minBlockchainPeers < 1 && !singleNodeTestnet)
			throwValidationError("minBlockchainPeers must be at least 1");

		if (this.minOutboundPeers < 0)
			throwValidationError("minOutboundPeers must be at least 0");

		if (this.minBlockchainPeers > this.maxPeers && !singleNodeTestnet)
			throwValidationError("minBlockchainPeers must not be greater than maxPeers");

		if (this.minOutboundPeers > this.maxPeers)
			throwValidationError("minOutboundPeers must not be greater than maxPeers");

		if (this.minOutboundPeers > this.maxDataPeers)
			throwValidationError("minOutboundPeers must not be greater than maxDataPeers");

		if (this.repositoryHealthCheckInterval < 1000L)
			throwValidationError("repositoryHealthCheckInterval must be at least 1000 milliseconds");

		if (this.repositoryHealthRestartTimeout < this.repositoryHealthCheckInterval * 2L)
			throwValidationError("repositoryHealthRestartTimeout must be at least twice repositoryHealthCheckInterval");

		if (this.minPeerConnectionTime <= 0)
			throwValidationError("minPeerConnectionTime must be greater than 0");

		if (this.maxPeerConnectionTime <= this.minPeerConnectionTime)
			throwValidationError("maxPeerConnectionTime must be greater than minPeerConnectionTime");

		if (this.peerPingTimeoutMillis < 500 || this.peerPingTimeoutMillis > 60000)
			throwValidationError("peerPingTimeoutMillis must be between 500 and 60000");

		if (this.peerPingFailureThreshold < 1 || this.peerPingFailureThreshold > 10)
			throwValidationError("peerPingFailureThreshold must be between 1 and 10");

		if (this.singleBlockResponseTimeout < 1000 || this.singleBlockResponseTimeout > 600000)
			throwValidationError("singleBlockResponseTimeout must be between 1000 and 600000");

		if (this.blocksBatchResponseTimeout < 1000 || this.blocksBatchResponseTimeout > 600000)
			throwValidationError("blocksBatchResponseTimeout must be between 1000 and 600000");

		if (this.qdnRequestTimeoutMillis < 3000 || this.qdnRequestTimeoutMillis > 600000)
			throwValidationError("qdnRequestTimeoutMillis must be between 3000 and 600000");

		if (this.qdnInitialChunkBatchSize < 1 || this.qdnInitialChunkBatchSize > 100)
			throwValidationError("qdnInitialChunkBatchSize must be between 1 and 100");

		if (this.qdnMaxChunkBatchSize < 1 || this.qdnMaxChunkBatchSize > 100)
			throwValidationError("qdnMaxChunkBatchSize must be between 1 and 100");

		if (this.qdnMaxChunkBatchSize < this.qdnInitialChunkBatchSize)
			throwValidationError("qdnMaxChunkBatchSize must not be less than qdnInitialChunkBatchSize");

		if (this.qdnSyncYieldBatchSize < 1 || this.qdnSyncYieldBatchSize > 100)
			throwValidationError("qdnSyncYieldBatchSize must be between 1 and 100");

		validatePirateUnifiedWalletSettings();
		validateDomainMapSettings();

		if (this.maxDataPeerIdleTime != null && this.maxDataPeerConnectionTime != null
				&& !this.maxDataPeerIdleTime.equals(this.maxDataPeerConnectionTime))
			throwValidationError("maxDataPeerIdleTime conflicts with deprecated maxDataPeerConnectionTime; configure only maxDataPeerIdleTime");

		if (this.getMaxDataPeerIdleTime() <= 0)
			throwValidationError("maxDataPeerIdleTime must be greater than 0");

		if (this.maxDataPeerIdleTime == null && this.maxDataPeerConnectionTime != null)
			LOGGER.warn("Setting maxDataPeerConnectionTime is deprecated and now means data-peer idle time; rename it to maxDataPeerIdleTime");

		this.minPeerVersion = validatePeerVersionSetting("minPeerVersion", this.minPeerVersion);

		if (this.chatMessageRetentionPeriod < 1)
			throwValidationError("chatMessageRetentionPeriod must be at least 1 millisecond");

		if (this.topOnly)
			throwValidationError("topOnly mode is no longer supported");

		try {
			StoragePolicy.valueOf(this.storagePolicy);
		} catch (IllegalArgumentException ex) {
			String possibleValues = EnumUtils.getNames(StoragePolicy.class, ", ");
			throwValidationError(String.format("storagePolicy must be one of: %s", possibleValues));
		}

		if (this.electrumTlsTrustMode != null) {
			try {
				org.qortium.crypto.ElectrumSSLSocketFactory.TrustMode.valueOf(this.electrumTlsTrustMode.trim().toUpperCase(Locale.ROOT));
			} catch (IllegalArgumentException ex) {
				String possibleValues = EnumUtils.getNames(org.qortium.crypto.ElectrumSSLSocketFactory.TrustMode.class, ", ");
				throwValidationError(String.format("electrumTlsTrustMode must be one of: %s", possibleValues));
			}
		}

		if (this.allowedTransports != null) {
			if (this.allowedTransports.isEmpty())
				throwValidationError("allowedTransports must contain at least one of: "
						+ EnumUtils.getNames(Transport.class, ", "));

			List<String> seen = new ArrayList<>();
			for (String name : this.allowedTransports) {
				String canonical = null;
				try {
					canonical = Transport.valueOf(name.trim().toUpperCase(Locale.ROOT)).name();
				} catch (RuntimeException ex) {
					throwValidationError("allowedTransports must contain only: "
							+ EnumUtils.getNames(Transport.class, ", ") + " (got: " + name + ")");
				}
				if (seen.contains(canonical))
					throwValidationError("allowedTransports must not contain duplicate transports: " + canonical);
				seen.add(canonical);
			}
		}

		validateOptionalPort("apiPort", this.apiPort);
		validateOptionalPort("listenPort", this.listenPort);
		validateOptionalPort("listenDataPort", this.listenDataPort);
		validateDistinctListenerPorts();

		if (this.maxPeers < 1)
			throwValidationError("maxPeers must be at least 1");

		if (this.maxDataPeers < 1)
			throwValidationError("maxDataPeers must be at least 1");

		if (this.minDataPeers < 1)
			throwValidationError("minDataPeers must be at least 1");

		if (this.minDataPeers > this.maxDataPeers)
			throwValidationError("minDataPeers must not be greater than maxDataPeers");

		if (this.i2pSamHost == null || this.i2pSamHost.trim().isEmpty())
			throwValidationError("i2pSamHost must not be blank");

		if (this.i2pSamPort <= 0 || this.i2pSamPort > 65535)
			throwValidationError("i2pSamPort must be between 1 and 65535");

		if (this.i2pChainKeyFile == null || this.i2pChainKeyFile.trim().isEmpty())
			throwValidationError("i2pChainKeyFile must not be blank");

		if (this.i2pDataKeyFile == null || this.i2pDataKeyFile.trim().isEmpty())
			throwValidationError("i2pDataKeyFile must not be blank");

		if (this.qdnPublishMaxSize < 1)
			throwValidationError("qdnPublishMaxSize must be at least 1 byte");

		if (this.publicQdnPublishMaxSize < 1)
			throwValidationError("publicQdnPublishMaxSize must be at least 1 byte");

		if (this.publicQdnPublishChunkMaxSize < 1)
			throwValidationError("publicQdnPublishChunkMaxSize must be at least 1 byte");

		if (this.publicQdnPublishChunkSessionLimit < 1)
			throwValidationError("publicQdnPublishChunkSessionLimit must be at least 1");

		if (this.publicApiWriteMaxBodySize < 1)
			throwValidationError("publicApiWriteMaxBodySize must be at least 1 byte");

		if (this.publicApiBuilderRequestsPerMinute < 1)
			throwValidationError("publicApiBuilderRequestsPerMinute must be at least 1");

		if (this.publicApiBuilderRateLimitBurst < 1)
			throwValidationError("publicApiBuilderRateLimitBurst must be at least 1");

		if (this.publicApiBuilderMaxConcurrentRequests < 1)
			throwValidationError("publicApiBuilderMaxConcurrentRequests must be at least 1");

		if (this.publicChatReadRequestsPerMinute < 1)
			throwValidationError("publicChatReadRequestsPerMinute must be at least 1");

		if (this.publicChatReadRateLimitBurst < 1)
			throwValidationError("publicChatReadRateLimitBurst must be at least 1");

		if (this.publicChatReadMaxConcurrentRequests < 1)
			throwValidationError("publicChatReadMaxConcurrentRequests must be at least 1");

		if (this.publicApiProcessRequestsPerMinute < 1)
			throwValidationError("publicApiProcessRequestsPerMinute must be at least 1");

		if (this.publicApiProcessRateLimitBurst < 1)
			throwValidationError("publicApiProcessRateLimitBurst must be at least 1");

		if (this.publicApiProcessMaxConcurrentRequests < 1)
			throwValidationError("publicApiProcessMaxConcurrentRequests must be at least 1");

		if (this.publicQdnApiMaxConcurrentRequests < 1)
			throwValidationError("publicQdnApiMaxConcurrentRequests must be at least 1");

		if (this.maxStorageCapacity != null && this.maxStorageCapacity < 1)
			throwValidationError("maxStorageCapacity must be at least 1 byte");
	}

	private void validateQdnRetainedSignatures() {
		if (this.qdnRetainedSignatures == null)
			throwValidationError("qdnRetainedSignatures must be an array; use [] to retain none");
		Set<String> seen = new HashSet<>();
		for (String value : this.qdnRetainedSignatures) {
			if (value == null || value.isBlank() || !value.equals(value.trim()))
				throwValidationError("qdnRetainedSignatures entries must be Base58-encoded transaction signatures");
			final byte[] decoded;
			try {
				decoded = Base58.decode(value);
			} catch (RuntimeException e) {
				throwValidationError("qdnRetainedSignatures entries must be Base58-encoded transaction signatures");
				return;
			}
			if (decoded.length != Transformer.SIGNATURE_LENGTH)
				throwValidationError("qdnRetainedSignatures entries must decode to 64 bytes");
			if (!seen.add(value))
				throwValidationError("qdnRetainedSignatures must not contain duplicates");
		}
	}

	public List<String> getQdnRetainedSignatures() {
		return List.copyOf(this.qdnRetainedSignatures);
	}

	private void validatePirateUnifiedWalletSettings() {
		if (this.pirateChainWalletUnified && (this.pirateChainWalletQdnSignature == null
				|| this.pirateChainWalletQdnSignature.isBlank()))
			throwValidationError("pirateChainWalletQdnSignature is required when pirateChainWalletUnified is enabled");

		if (this.pirateChainWalletQdnSignature == null)
			return;

		if (!this.pirateChainWalletQdnSignature.equals(this.pirateChainWalletQdnSignature.trim()))
			throwValidationError("pirateChainWalletQdnSignature must be a Base58-encoded transaction signature");

		final byte[] signature;
		try {
			signature = Base58.decode(this.pirateChainWalletQdnSignature);
		} catch (RuntimeException e) {
			throwValidationError("pirateChainWalletQdnSignature must be a Base58-encoded transaction signature");
			return;
		}

		if (signature.length != Transformer.SIGNATURE_LENGTH)
			throwValidationError("pirateChainWalletQdnSignature must decode to "
					+ Transformer.SIGNATURE_LENGTH + " bytes");
	}

	private static void validateOptionalPort(String settingName, Integer port) {
		if (port == null)
			return;

		if (port <= 0 || port > 65535)
			throwValidationError(settingName + " must be between 1 and 65535");
	}

	/**
	 * All three services bind the same address by default, so their resolved ports
	 * must differ. Use the getters here because a missing setting still resolves to
	 * a network-specific default listener port.
	 */
	private void validateDistinctListenerPorts() {
		int apiPort = this.getApiPort();
		int listenPort = this.getListenPort();
		int qdnListenPort = this.getQDNListenPort();

		validateDistinctListenerPorts("apiPort", apiPort, "listenPort", listenPort);
		validateDistinctListenerPorts("apiPort", apiPort, "listenDataPort", qdnListenPort);
		validateDistinctListenerPorts("listenPort", listenPort, "listenDataPort", qdnListenPort);
	}

	private static void validateDistinctListenerPorts(String firstSetting, int firstPort, String secondSetting, int secondPort) {
		if (firstPort == secondPort)
			throwValidationError(firstSetting + " and " + secondSetting + " must not use the same listener port: " + firstPort);
	}

	private static Map<String, String> defaultBitcoinyNetworks() {
		Map<String, String> networks = new LinkedHashMap<>();
		for (String currencyCode : BitcoinyChainSpecs.currencyCodes())
			networks.put(currencyCode, BitcoinyChainSpecs.MAIN);

		return networks;
	}

	private void normaliseBitcoinyNetworks() {
		Map<String, String> normalisedNetworks = defaultBitcoinyNetworks();
		if (this.bitcoinyNetworks != null) {
			for (Map.Entry<String, String> entry : this.bitcoinyNetworks.entrySet()) {
				if (entry.getKey() == null || entry.getValue() == null)
					continue;

				String currencyCode = entry.getKey().trim().toUpperCase(Locale.ROOT);
				String networkName = entry.getValue().trim().toUpperCase(Locale.ROOT);

				BitcoinyChainSpec spec = BitcoinyChainSpecs.fromCurrencyCode(currencyCode);
				if (spec == null)
					throwValidationError("Unsupported Bitcoiny network coin: " + entry.getKey());

				if (spec.getNetwork(networkName) == null)
					throwValidationError(String.format("Unsupported %s Bitcoiny network: %s", currencyCode, entry.getValue()));

				normalisedNetworks.put(currencyCode, networkName);
			}
		}

		this.bitcoinyNetworks = normalisedNetworks;
	}

	private void normaliseBitcoinyServers() {
		this.bitcoinyServers = normaliseBitcoinyServersMap(this.bitcoinyServers);
	}

	private static Map<String, Map<String, BitcoinyServerSettings>> normaliseBitcoinyServersMap(Map<String, ? extends Map<String, BitcoinyServerSettings>> serverSettings) {
		Map<String, Map<String, BitcoinyServerSettings>> normalisedServers = new LinkedHashMap<>();
		if (serverSettings == null)
			return normalisedServers;

		for (Map.Entry<String, ? extends Map<String, BitcoinyServerSettings>> coinEntry : serverSettings.entrySet()) {
			if (coinEntry.getKey() == null)
				continue;

			String currencyCode = coinEntry.getKey().trim().toUpperCase(Locale.ROOT);
			BitcoinyChainSpec spec = BitcoinyChainSpecs.fromCurrencyCode(currencyCode);
			if (spec == null)
				throwValidationError("Unsupported Bitcoiny server coin: " + coinEntry.getKey());

			Map<String, BitcoinyServerSettings> normalisedNetworkServers = new LinkedHashMap<>();
			Map<String, BitcoinyServerSettings> networkSettings = coinEntry.getValue();
			if (networkSettings != null) {
				for (Map.Entry<String, BitcoinyServerSettings> networkEntry : networkSettings.entrySet()) {
					if (networkEntry.getKey() == null)
						continue;

					String networkName = networkEntry.getKey().trim().toUpperCase(Locale.ROOT);
					if (spec.getNetwork(networkName) == null)
						throwValidationError(String.format("Unsupported %s Bitcoiny server network: %s", currencyCode, networkEntry.getKey()));

					normalisedNetworkServers.put(networkName, normaliseBitcoinyServerSettings(networkEntry.getValue()));
				}
			}

			if (!normalisedNetworkServers.isEmpty())
				normalisedServers.put(currencyCode, normalisedNetworkServers);
		}

		return normalisedServers;
	}

	private static BitcoinyServerSettings normaliseBitcoinyServerSettings(BitcoinyServerSettings settings) {
		BitcoinyServerSettings normalisedSettings = new BitcoinyServerSettings();
		if (settings == null)
			return normalisedSettings;

		normalisedSettings.setReplaceDefaults(settings.isReplaceDefaults());
		normalisedSettings.setServers(normaliseBitcoinyServerList(settings.getServers()));
		normalisedSettings.setDisabledServers(normaliseBitcoinyServerList(settings.getDisabledServers()));
		return normalisedSettings;
	}

	private static List<BitcoinyServer> normaliseBitcoinyServerList(List<BitcoinyServer> servers) {
		LinkedHashSet<BitcoinyServer> normalisedServers = new LinkedHashSet<>();
		if (servers != null) {
			for (BitcoinyServer server : servers)
				normalisedServers.add(normaliseBitcoinyServer(server));
		}

		return new ArrayList<>(normalisedServers);
	}

	private static BitcoinyServer normaliseBitcoinyServer(BitcoinyServer server) {
		if (server == null)
			throwValidationError("Bitcoiny server entry must not be null");

		String hostName = server.getHostName() == null ? null : server.getHostName().trim().toLowerCase(Locale.ROOT);
		if (hostName == null || hostName.isEmpty())
			throwValidationError("Bitcoiny server hostName is required");
		if (hostName.endsWith(".onion"))
			throwValidationError("Bitcoiny server hostName must not be an onion address: " + hostName);

		int port = server.getPort();
		if (port <= 0 || port > 65535)
			throwValidationError("Bitcoiny server port must be between 1 and 65535: " + port);

		String connectionType = server.getConnectionType() == null ? null : server.getConnectionType().trim().toUpperCase(Locale.ROOT);
		if (!"SSL".equals(connectionType) && !"TCP".equals(connectionType))
			throwValidationError("Bitcoiny server connectionType must be SSL or TCP");

		String certificateSha256Fingerprint = ElectrumSSLSocketFactory.normalizeSha256Fingerprint(server.getCertificateSha256Fingerprint());
		if (certificateSha256Fingerprint != null && !certificateSha256Fingerprint.matches("[0-9a-f]{64}"))
			throwValidationError("Bitcoiny server certificateSha256Fingerprint must be a SHA-256 hex fingerprint");

		return new BitcoinyServer(hostName, port, connectionType, certificateSha256Fingerprint);
	}

	private void setAdditionalDefaults() {
		// MOXy replaces missing reference fields with null, so apply the reviewed bundle pin after unmarshalling.
		if (this.pirateChainWalletQdnSignature == null)
			this.pirateChainWalletQdnSignature = PIRATE_UNIFIED_V1_2_5_QDN_SIGNATURE;

		// Populate defaults for maxThreadsPerMessageType. If any are specified in settings.json, they will take priority.
		maxThreadsPerMessageType.add(new ThreadLimit("ARBITRARY_DATA_FILE", 5));
		maxThreadsPerMessageType.add(new ThreadLimit("GET_ARBITRARY_DATA_FILE", 15));
		maxThreadsPerMessageType.add(new ThreadLimit("GET_ARBITRARY_DATA_FILES", 5));   // New in v5.10
		maxThreadsPerMessageType.add(new ThreadLimit("ARBITRARY_DATA", 5));
		maxThreadsPerMessageType.add(new ThreadLimit("GET_ARBITRARY_DATA", 5));
		maxThreadsPerMessageType.add(new ThreadLimit("ARBITRARY_DATA_FILE_LIST", 50));
		maxThreadsPerMessageType.add(new ThreadLimit("GET_ARBITRARY_DATA_FILE_LIST", 50));
		maxThreadsPerMessageType.add(new ThreadLimit("ARBITRARY_SIGNATURES", 5));
		maxThreadsPerMessageType.add(new ThreadLimit("ARBITRARY_METADATA", 5));
		maxThreadsPerMessageType.add(new ThreadLimit("GET_ARBITRARY_METADATA", 100));
		maxThreadsPerMessageType.add(new ThreadLimit("GET_TRANSACTION", 50));
		maxThreadsPerMessageType.add(new ThreadLimit("TRANSACTION_SIGNATURES", 50));
		maxThreadsPerMessageType.add(new ThreadLimit("TRADE_PRESENCES", 50));
		// Bundle import can entail bounded Ed25519 and MemoryPoW verification; keep it from
		// monopolizing network workers. Inventory responses are cheaper but still serialize cohorts.
		maxThreadsPerMessageType.add(new ThreadLimit("ONLINE_ACCOUNT_BUNDLES", 2));
		maxThreadsPerMessageType.add(new ThreadLimit("GET_ONLINE_ACCOUNT_BUNDLES", 5));
		// Archive-chunk fast-sync serving handlers: bound them like the other GET_* serving types so a peer can't
		// pin the network worker pool with concurrent archive manifest/chunk reads.
		maxThreadsPerMessageType.add(new ThreadLimit("GET_ARCHIVE_MANIFEST", 5));
		maxThreadsPerMessageType.add(new ThreadLimit("GET_ARCHIVE_CHUNK", 10));
	}

	// Getters / setters

	public String getUserPath() {
		return this.userPath;
	}

	public String getLocaleLang() {
		return this.localeLang;
	}

	public boolean isApiEnabled() {
		return this.apiEnabled;
	}

	public int getApiPort() {
		if (this.apiPort != null)
			return this.apiPort;

		return this.isTestNet ? TESTNET_API_PORT : MAINNET_API_PORT;
	}

	public String[] getApiWhitelist() {
		if (!this.apiWhitelistEnabled) {
			// Allow all connections if the whitelist is disabled
			return new String[] {"0.0.0.0/0", "::/0"};
		}
		return this.apiWhitelist;
	}

	public boolean isPublicApiWhitelistEnabled() {
		return this.publicApiWhitelistEnabled;
	}

	public String[] getPublicApiWhitelist() {
		return this.publicApiWhitelist != null ? this.publicApiWhitelist : new String[0];
	}

	public String[] getPublicApiPaths() {
		return this.publicApiPaths != null ? this.publicApiPaths : new String[0];
	}

	public boolean isApiKeyRemoteAccessEnabled() {
		return this.apiKeyRemoteAccessEnabled;
	}

	public long getPublicApiWriteMaxBodySize() {
		return this.publicApiWriteMaxBodySize;
	}

	public int getPublicApiBuilderRequestsPerMinute() {
		return this.publicApiBuilderRequestsPerMinute;
	}

	public int getPublicApiBuilderRateLimitBurst() {
		return this.publicApiBuilderRateLimitBurst;
	}

	public int getPublicApiBuilderMaxConcurrentRequests() {
		return this.publicApiBuilderMaxConcurrentRequests;
	}

	public int getPublicChatReadRequestsPerMinute() {
		return this.publicChatReadRequestsPerMinute;
	}

	public int getPublicChatReadRateLimitBurst() {
		return this.publicChatReadRateLimitBurst;
	}

	public int getPublicChatReadMaxConcurrentRequests() {
		return this.publicChatReadMaxConcurrentRequests;
	}

	public int getPublicApiProcessRequestsPerMinute() {
		return this.publicApiProcessRequestsPerMinute;
	}

	public int getPublicApiProcessRateLimitBurst() {
		return this.publicApiProcessRateLimitBurst;
	}

	public int getPublicApiProcessMaxConcurrentRequests() {
		return this.publicApiProcessMaxConcurrentRequests;
	}

	public int getPublicQdnApiMaxConcurrentRequests() {
		return this.publicQdnApiMaxConcurrentRequests;
	}

	public boolean isApiRestricted() {
		// Explicitly set value takes precedence
		if (this.apiRestricted != null)
			return this.apiRestricted;

		// Not set in config file, so restrict if not testnet
		return !BlockChain.getInstance().isTestChain();
	}

	public String getOurExternalIpAddress() {
		return this.ourExternalIpAddress;
	}

	public String getApiKeyPath() {
		return this.apiKeyPath;
	}

	public boolean isApiLoggingEnabled() {
		return this.apiLoggingEnabled;
	}

	public boolean isApiDocumentationEnabled() {
		return this.apiDocumentationEnabled;
	}

	public String getSslKeystorePathname() {
		return this.sslKeystorePathname;
	}

	public String getSslKeystorePassword() {
		return this.sslKeystorePassword;
	}

	public int getDomainMapPort() {
		if (this.domainMapPort != null)
			return this.domainMapPort;

		return this.isTestNet ? TESTNET_DOMAIN_MAP_PORT : MAINNET_DOMAIN_MAP_PORT;
	}

	public boolean isDomainMapEnabled() {
		return this.domainMapEnabled;
	}

	public boolean isDomainMapLoggingEnabled() {
		return this.domainMapLoggingEnabled;
	}

	/**
	 * Domain-map entries keyed by lower-cased host name. Hosts are case-insensitive, so callers should
	 * look up {@code serverName.toLowerCase(Locale.ROOT)}. An apex domain (exactly one dot) also gets a
	 * {@code www.} alias, matching the original behaviour.
	 */
	public Map<String, DomainMap> getDomainMapEntries() {
		HashMap<String, DomainMap> map = new HashMap<>();
		if (this.domainMap == null)
			return map;

		for (DomainMap dMap : this.domainMap) {
			String domain = dMap.getDomain().trim().toLowerCase(Locale.ROOT);
			map.put(domain, dMap);

			// If the domain doesn't include a subdomain then add a www. alternative
			if (domain.chars().filter(c -> c == '.').count() == 1) {
				map.put("www.".concat(domain), dMap);
			}
		}
		return map;
	}

	/** Configured public gateway origin for domain-mapped pages, without a trailing slash, or {@code null}. */
	public String getDomainMapGatewayUrl() {
		return this.domainMapGatewayUrl;
	}


	public int getGatewayPort() {
		if (this.gatewayPort != null)
			return this.gatewayPort;

		return this.isTestNet ? TESTNET_GATEWAY_PORT : MAINNET_GATEWAY_PORT;
	}

	public boolean isGatewayEnabled() {
		return this.gatewayEnabled;
	}

	public boolean isGatewayLoggingEnabled() {
		return this.gatewayLoggingEnabled;
	}

	public boolean isGatewayLoopbackEnabled() {
		return this.gatewayLoopbackEnabled;
	}


	public int getDevProxyPort() {
		if (this.devProxyPort != null)
			return this.devProxyPort;

		return this.isTestNet ? TESTNET_DEV_PROXY_PORT : MAINNET_DEV_PROXY_PORT;
	}

	public boolean isDevProxyEnabled() {
		return this.devProxyEnabled;
	}

	public boolean isDevProxyLoggingEnabled() {
		return this.devProxyLoggingEnabled;
	}

	public boolean isDevProxyUnsafeEvalEnabled() {
		return this.devProxyUnsafeEvalEnabled;
	}

	public boolean getWipeUnconfirmedOnStart() {
		return this.wipeUnconfirmedOnStart;
	}

	public int getMaxUnconfirmedPerAccount() {
		return this.maxUnconfirmedPerAccount;
	}

	public int getMaxTransactionTimestampFuture() {
		return this.maxTransactionTimestampFuture;
	}

	public int getMaxRecentChatMessagesPerAccount() {
		return this.maxRecentChatMessagesPerAccount;
	}

	public long getRecentChatMessagesMaxAge() {
		return recentChatMessagesMaxAge;
	}

	public long getChatMessageRetentionPeriod() {
		return this.chatMessageRetentionPeriod;
	}

	public int getBlockCacheSize() {
		return this.blockCacheSize;
	}

	public int getHsqldbCacheRows() {
		return this.hsqldbCacheRows;
	}

	public int getHsqldbCacheSize() {
		return this.hsqldbCacheSize;
	}

	public int getMaxTransactionsPerBlock() {
		return this.maxTransactionsPerBlock;
	}

	public boolean isTestNet() {
		return this.isTestNet;
	}

	public boolean isSingleNodeTestnet() {
		return this.singleNodeTestnet;
	}

	public int getListenPort() {
		if (this.listenPort != null)
			return this.listenPort;

		return this.isTestNet ? TESTNET_LISTEN_PORT : MAINNET_LISTEN_PORT;
	}

	public int getQDNListenPort() {
		if (this.listenDataPort != null)
			return this.listenDataPort;
		return this.isTestNet ? TESTNET_QDN_LISTEN_PORT : MAINNET_QDN_LISTEN_PORT;
	}

	public int getDefaultListenPort() {
		return this.isTestNet ? TESTNET_LISTEN_PORT : MAINNET_LISTEN_PORT;
	}

	public int getDefaultQDNListenPort() {
		return this.isTestNet ? TESTNET_QDN_LISTEN_PORT : MAINNET_QDN_LISTEN_PORT;
	}

	public String getBindAddress() {
		return this.bindAddress;
	}

	public String getBindAddressFallback() {
		return this.bindAddressFallback;
	}

	public boolean isUPnPEnabled() {
		return this.uPnPEnabled;
	}

	public int getMinBlockchainPeers() {
		if (singleNodeTestnet)
			return 0;

		return this.minBlockchainPeers;
	}

	public int getMinOutboundPeers() {
		return this.minOutboundPeers;
	}

	public int getMaxPeers() {
		return this.maxPeers;
	}

	public int getMaxDataPeers() {
		return this.maxDataPeers;
	}

	public int getMinDataPeers() {
		return this.minDataPeers;
	}

	/** @return the configured transports in preference order (never null/empty; defaults to [IP, I2P]). */
	public List<Transport> getAllowedTransports() {
		if (this.allowedTransports == null || this.allowedTransports.isEmpty())
			return List.of(Transport.IP, Transport.I2P);

		// Names are validated/normalised at load (validate) and on the writable path; parse defensively.
		List<Transport> result = new ArrayList<>(this.allowedTransports.size());
		for (String name : this.allowedTransports)
			result.add(Transport.valueOf(name.trim().toUpperCase(Locale.ROOT)));
		return result;
	}

	/** @return true if direct IP (TCP) transport is allowed (so the node may bind/advertise/dial direct). */
	public boolean isIPAllowed() {
		return getAllowedTransports().contains(Transport.IP);
	}

	/** Alias for {@link #isIPAllowed()}. */
	public boolean isDirectAllowed() {
		return isIPAllowed();
	}

	public boolean isI2PEnabled() {
		return getAllowedTransports().contains(Transport.I2P);
	}

	/** @return true if I2P is allowed and preferred over direct IP (I2P listed before IP, or IP not allowed). */
	public boolean isI2PPreferred() {
		List<Transport> transports = getAllowedTransports();
		if (!transports.contains(Transport.I2P))
			return false;
		int i2p = transports.indexOf(Transport.I2P);
		int ip = transports.indexOf(Transport.IP);
		return ip < 0 || i2p < ip;
	}

	/** @return true if only I2P is allowed (I2P enabled and direct IP disallowed). */
	public boolean isI2POnly() {
		return isI2PEnabled() && !isIPAllowed();
	}

	public String getI2PSamHost() {
		return this.i2pSamHost;
	}

	public int getI2PSamPort() {
		return this.i2pSamPort;
	}

	public Path getI2PChainKeyPath() {
		return resolveUserPath(this.i2pChainKeyFile);
	}

	public Path getI2PDataKeyPath() {
		return resolveUserPath(this.i2pDataKeyFile);
	}

	public boolean isI2PEmbeddedRouterEnabled() {
		return this.i2pEmbeddedRouter;
	}

	public boolean isRecordPeerExchangeEnabled() {
		return this.recordPeerExchange;
	}

	private Path resolveUserPath(String configuredPath) {
		Path path = Paths.get(configuredPath);
		if (path.isAbsolute())
			return path;

		return Paths.get(this.getUserPath()).resolve(path);
	}

	public int getMaxNetworkThreadPoolSize() {
		return this.maxNetworkThreadPoolSize;
	}

	public int getNetworkPoWComputePoolSize() {
		return this.networkPoWComputePoolSize;
	}

	public int getMaxRetries() { return this.maxRetries; }

	public long getRecoveryModeTimeout() {
		return recoveryModeTimeout;
	}

	/** @deprecated peer-claim orphaning has been retired and this compatibility input is ignored. */
	@Deprecated
	public boolean isRecoveryWatchdogEnabled() { return false; }

	/** @deprecated peer-claim orphaning has been retired and this compatibility input is ignored. */
	@Deprecated
	public boolean isDevelopmentPeerClaimOrphaningEnabled() {
		return false;
	}

	public String getMinPeerVersion() { return this.minPeerVersion; }

	public boolean getAllowConnectionsWithOlderPeerVersions() { return this.allowConnectionsWithOlderPeerVersions; }

	public int getMinPeerConnectionTime() { return this.minPeerConnectionTime; }

	public int getMaxPeerConnectionTime() { return this.maxPeerConnectionTime; }

	public int getPeerPingTimeoutMillis() { return this.peerPingTimeoutMillis; }

	public int getPeerPingFailureThreshold() { return this.peerPingFailureThreshold; }

	public int getMaxDataPeerIdleTime() {
		if (this.maxDataPeerIdleTime != null)
			return this.maxDataPeerIdleTime;
		if (this.maxDataPeerConnectionTime != null)
			return this.maxDataPeerConnectionTime;
		return 30 * 60;
	}

	public String getDataPeerIdleSettingSource() {
		if (this.maxDataPeerIdleTime != null)
			return "maxDataPeerIdleTime";
		if (this.maxDataPeerConnectionTime != null)
			return "maxDataPeerConnectionTime (deprecated alias)";
		return "default";
	}

	/** @deprecated use {@link #getMaxDataPeerIdleTime()}. */
	@Deprecated
	public int getMaxDataPeerConnectionTime() {
		return this.getMaxDataPeerIdleTime();
	}

	public boolean isWalletEnabled(String coinKey) {
		ForeignBlockchainRegistry.Entry foreignBlockchain = ForeignBlockchainRegistry.fromString(coinKey);
		if (foreignBlockchain != null)
			coinKey = foreignBlockchain.getCurrencyCode();

		if (this.wallets == null || !this.wallets.containsKey(coinKey))
			return true;

		return this.wallets.get(coinKey);
	}

	public boolean enableWallet(String coinKey) {
		ForeignBlockchainRegistry.Entry foreignBlockchain = ForeignBlockchainRegistry.fromString(coinKey);
		if (foreignBlockchain == null) {
			LOGGER.warn("Unknown coinKey: " + coinKey);
			return false;
		}

		this.wallets.put(foreignBlockchain.getCurrencyCode(), true);	// Next call to wallet.getInstance() will create it if needed
		return true;		
	}

	public boolean disableWallet(String coinKey) {
		ForeignBlockchainRegistry.Entry foreignBlockchain = ForeignBlockchainRegistry.fromString(coinKey);
		if (foreignBlockchain == null) {
			LOGGER.warn("Unknown coinKey: " + coinKey);
			return false;
		}

		this.wallets.put(foreignBlockchain.getCurrencyCode(), false);

		// Disable first so a concurrent status read cannot recreate a terminated controller
		// while the stop is still in progress. stopInstance() deliberately never creates one.
		if (ForeignBlockchainRegistry.PIRATECHAIN_NAME.equals(foreignBlockchain.name()))
			return PirateChainWalletController.stopInstance();

		return true;		
	}

	public String getBlockchainConfig() {
		return this.blockchainConfig;
	}

	public BitcoinyNetwork getBitcoinyNetwork(String currencyCode) {
		BitcoinyChainSpec spec = BitcoinyChainSpecs.fromCurrencyCode(currencyCode);
		if (spec == null)
			throw new IllegalArgumentException("Unsupported Bitcoiny coin: " + currencyCode);

		BitcoinyNetwork network = spec.getNetwork(getBitcoinyNetworkName(spec.getCurrencyCode()));
		if (network == null)
			throw new IllegalArgumentException(String.format("Unsupported %s Bitcoiny network: %s", spec.getCurrencyCode(), getBitcoinyNetworkName(spec.getCurrencyCode())));

		return network;
	}

	public String getBitcoinyNetworkName(String currencyCode) {
		String normalisedCurrencyCode = currencyCode.toUpperCase(Locale.ROOT);
		if (this.bitcoinyNetworks == null)
			return BitcoinyChainSpecs.MAIN;

		return this.bitcoinyNetworks.getOrDefault(normalisedCurrencyCode, BitcoinyChainSpecs.MAIN);
	}

	public Map<String, Map<String, BitcoinyServerSettings>> getBitcoinyServers() {
		return copyBitcoinyServers(this.bitcoinyServers);
	}

	public BitcoinyServerSettings getBitcoinyServerSettings(String currencyCode, String networkName) {
		if (currencyCode == null || networkName == null || this.bitcoinyServers == null)
			return null;

		Map<String, BitcoinyServerSettings> networkSettings = this.bitcoinyServers.get(currencyCode.trim().toUpperCase(Locale.ROOT));
		if (networkSettings == null)
			return null;

		BitcoinyServerSettings settings = networkSettings.get(networkName.trim().toUpperCase(Locale.ROOT));
		return settings == null ? null : new BitcoinyServerSettings(settings);
	}

	private static Map<String, Map<String, BitcoinyServerSettings>> copyBitcoinyServers(Map<String, Map<String, BitcoinyServerSettings>> bitcoinyServers) {
		Map<String, Map<String, BitcoinyServerSettings>> copy = new LinkedHashMap<>();
		if (bitcoinyServers == null)
			return copy;

		for (Map.Entry<String, Map<String, BitcoinyServerSettings>> coinEntry : bitcoinyServers.entrySet()) {
			Map<String, BitcoinyServerSettings> networkCopy = new LinkedHashMap<>();
			if (coinEntry.getValue() != null) {
				for (Map.Entry<String, BitcoinyServerSettings> networkEntry : coinEntry.getValue().entrySet())
					networkCopy.put(networkEntry.getKey(), new BitcoinyServerSettings(networkEntry.getValue()));
			}

			copy.put(coinEntry.getKey(), networkCopy);
		}

		return copy;
	}

	public PirateChainNet getPirateChainNet() {
		return this.pirateChainNet;
	}

	public int getMaxTradeOfferAttempts() {
		return this.maxTradeOfferAttempts;
	}

	public boolean isMoneroWalletEnabled() { return this.moneroWalletEnabled; }
	public boolean isMoneroWalletSendEnabled() { return this.moneroWalletSendEnabled; }

	public String getMoneroDaemonUri() { return this.moneroDaemonUri; }
    public List<String> getMoneroDaemonUris() {
        var endpoints = new java.util.LinkedHashSet<String>();
        if (this.moneroDaemonUri != null) endpoints.add(this.moneroDaemonUri);
        if (this.moneroDaemonUris == null || this.moneroDaemonUris.size() > 8) throw new IllegalArgumentException("Invalid XMR daemon pool");
        endpoints.addAll(this.moneroDaemonUris);
        if (endpoints.contains(null)) throw new IllegalArgumentException("Invalid XMR daemon pool");
        return List.copyOf(endpoints);
    }

	public String getWalletsPath() {
		return this.walletsPath;
	}

	public int getArrrDefaultBirthday() {
		return this.arrrDefaultBirthday;
	}

	public boolean isPirateChainWalletUnified() {
		return this.pirateChainWalletUnified;
	}

	public String getPirateChainWalletQdnSignature() {
		return this.pirateChainWalletQdnSignature;
	}

	public boolean isPirateChainWalletDebugLogging() {
		return this.pirateChainWalletDebugLogging;
	}

	public boolean isTradebotSystrayEnabled() {
		return this.tradebotSystrayEnabled;
	}

	public Long getSlowQueryThreshold() {
		return this.slowQueryThreshold;
	}

	public String getRepositoryPath() {
		return this.repositoryPath;
	}

	public int getRepositoryConnectionPoolSize() {
		return this.repositoryConnectionPoolSize;
	}

	public boolean isRepositoryHealthWatchdogEnabled() {
		return this.repositoryHealthWatchdogEnabled;
	}

	public long getRepositoryHealthCheckInterval() {
		return this.repositoryHealthCheckInterval;
	}

	public long getRepositoryHealthRestartTimeout() {
		return this.repositoryHealthRestartTimeout;
	}

	public String getExportPath() {
		return this.exportPath;
	}

	public String getBootstrapFilenamePrefix() {
		return this.bootstrapFilenamePrefix;
	}

	public boolean isFastSyncEnabled() {
		return this.fastSyncEnabled;
	}

	public boolean isFastSyncEnabledWhenResolvingFork() {
		return this.fastSyncEnabledWhenResolvingFork;
	}

	public int getMaxBlocksPerRequest() { return this.maxBlocksPerRequest; }

	public int getMaxBlocksPerResponse() { return this.maxBlocksPerResponse; }

	public int getSingleBlockResponseTimeout() { return this.singleBlockResponseTimeout; }

	public int getBlocksBatchResponseTimeout() { return this.blocksBatchResponseTimeout; }

	public boolean isBlocksBatchAutoDegrade() { return this.blocksBatchAutoDegrade; }

	public boolean isArchiveServingEnabled() {
		return this.archiveServingEnabled;
	}

	public boolean isArchiveFastReplayEnabled() {
		return this.archiveFastReplayEnabled;
	}

	/** @deprecated hosted whole-database bootstrap has been retired and cannot suppress archive fast-sync. */
	@Deprecated
	public boolean isArchiveFastReplayOnlyWhenBootstrapDisabled() {
		return false;
	}

	public AutoUpdateMode getAutoUpdateMode() {
		if (this.autoUpdateMode != null)
			return this.autoUpdateMode;

		return AutoUpdateMode.OFF;
	}

	public boolean isAutoRestartEnabled() {
		return this.autoRestartEnabled;
	}

	public String[] getBootstrapHosts() {
		return new String[0];
	}

	public boolean hasBootstrapHostsConfigured() {
		return false;
	}

	public String getListsPath() {
		return this.listsPath;
	}

	public String[] getNtpServers() {
		return this.ntpServers;
	}

	public Long getTestNtpOffset() {
		return this.testNtpOffset;
	}

	public long getRepositoryBackupInterval() {
		return this.repositoryBackupInterval;
	}

	public boolean getShowBackupNotification() {
		return this.showBackupNotification;
	}

	public long getRepositoryMaintenanceMinInterval() {
		return this.repositoryMaintenanceMinInterval;
	}

	public long getRepositoryMaintenanceMaxInterval() {
		return this.repositoryMaintenanceMaxInterval;
	}

	public boolean getShowMaintenanceNotification() {
		return this.showMaintenanceNotification;
	}

	public long getRepositoryCheckpointInterval() {
		return this.repositoryCheckpointInterval;
	}

	public boolean getShowCheckpointNotification() {
		return this.showCheckpointNotification;
	}

	public String[] getInitialPeers() {
		if (this.initialPeers == null || this.initialPeers.length == 0)
			return new String[0];

		Set<String> configuredPeers = new LinkedHashSet<>(this.initialPeers.length);
		for (String initialPeer : this.initialPeers) {
			if (initialPeer == null)
				continue;

			String trimmedPeer = initialPeer.trim();
			if (!trimmedPeer.isEmpty())
				configuredPeers.add(trimmedPeer);
		}

		return configuredPeers.toArray(new String[0]);
	}

	public boolean hasInitialPeersConfigured() {
		return this.getInitialPeers().length > 0;
	}

	public String[] getInitialDataPeers() {
		if (this.initialDataPeers == null || this.initialDataPeers.length == 0)
			return new String[0];

		Set<String> configuredPeers = new LinkedHashSet<>(this.initialDataPeers.length);
		for (String initialDataPeer : this.initialDataPeers) {
			if (initialDataPeer == null)
				continue;

			String trimmedPeer = initialDataPeer.trim();
			if (!trimmedPeer.isEmpty())
				configuredPeers.add(trimmedPeer);
		}

		return configuredPeers.toArray(new String[0]);
	}

	public boolean hasInitialDataPeersConfigured() {
		return this.getInitialDataPeers().length > 0;
	}

	public List<String> getFixedNetwork() {
		return fixedNetwork;
	}

	public long getAtStatesMaxLifetime() {
		return this.atStatesMaxLifetime;
	}

	public long getAtStatesTrimInterval() {
		return this.atStatesTrimInterval;
	}

	public int getAtStatesTrimBatchSize() {
		return this.atStatesTrimBatchSize;
	}

	public int getAtStatesTrimLimit() {
		return this.atStatesTrimLimit;
	}

	public long getOnlineSignaturesTrimInterval() {
		return this.onlineSignaturesTrimInterval;
	}

	public int getOnlineSignaturesTrimBatchSize() {
		return this.onlineSignaturesTrimBatchSize;
	}

	public boolean isLite() {
		return this.lite;
	}

	public boolean isTopOnly() {
		return this.topOnly;
	}

	public int getPruneBlockLimit() {
		// Never prune more than twice the block reward batch size, as the data is needed when processing/orphaning
		int minPruneBlockLimit = BlockChain.getInstance().getBlockRewardBatchSize() * 2;
		return Math.max(this.pruneBlockLimit, minPruneBlockLimit);
	}

	public long getAtStatesPruneInterval() {
		return this.atStatesPruneInterval;
	}

	public int getAtStatesPruneBatchSize() {
		return this.atStatesPruneBatchSize;
	}

	public long getBlockPruneInterval() {
		return this.blockPruneInterval;
	}

	public int getBlockPruneBatchSize() {
		return this.blockPruneBatchSize;
	}

	public boolean isNamesIntegrityCheckEnabled() {
		return this.namesIntegrityCheckEnabled;
	}


	public boolean isArchiveEnabled() {
		if (this.topOnly) {
			return false;
		}
		return this.archiveEnabled;
	}

	public long getArchiveInterval() {
		return this.archiveInterval;
	}

	public int getDefaultArchiveVersion() {
		return this.defaultArchiveVersion;
	}


	/** @deprecated hosted whole-database bootstrap has been retired; use archive fast-sync or normal sync. */
	@Deprecated
	public boolean getBootstrap() {
		return false;
	}


	public int getGapLimit() {
		return this.gapLimit;
	}

	public int getBitcoinjLookaheadSize() {
		return bitcoinjLookaheadSize;
	}

	public int getBlockchainCacheLimit() {
		return blockchainCacheLimit;
	}

	public boolean isQdnEnabled() {
		return this.qdnEnabled;
	}

	public String getDataPath() {
		return this.dataPath;
	}

	public String getTempDataPath() {
		if (this.tempDataPath != null) {
			return this.tempDataPath;
		}
		// Default the temp path to a "_temp" folder inside the data directory
		return Paths.get(this.getDataPath(), "_temp").toString();
	}

	public StoragePolicy getStoragePolicy() {
		return StoragePolicy.valueOf(this.storagePolicy);
	}

	public boolean isQdnPushOnPublishEnabled() {
		return this.qdnPushOnPublishEnabled;
	}

	public boolean isDirectDataRetrievalEnabled() {
		return this.directDataRetrievalEnabled;
	}

	public int getQdnRequestTimeoutMillis() {
		return this.qdnRequestTimeoutMillis;
	}

	public int getQdnInitialChunkBatchSize() {
		return this.qdnInitialChunkBatchSize;
	}

	public int getQdnMaxChunkBatchSize() {
		return this.qdnMaxChunkBatchSize;
	}

	public boolean isQdnAdaptiveBatching() {
		return this.qdnAdaptiveBatching;
	}

	public boolean isQdnYieldDuringSync() {
		return this.qdnYieldDuringSync;
	}

	public int getQdnSyncYieldBatchSize() {
		return this.qdnSyncYieldBatchSize;
	}

	public boolean isOriginalCopyIndicatorFileEnabled() {
		return this.originalCopyIndicatorFileEnabled;
	}

	public Long getBuiltDataExpiryInterval() {
		return this.builtDataExpiryInterval;
	}

	public boolean shouldValidateAllDataLayers() {
		return this.validateAllDataLayers;
	}

	public boolean isPublicDataEnabled() {
		return this.publicDataEnabled;
	}

	public boolean isPrivateDataEnabled() {
		return this.privateDataEnabled;
	}

	public Long getMaxStorageCapacity() {
		return this.maxStorageCapacity;
	}

	public long getQdnPublishMaxSize() {
		return this.qdnPublishMaxSize;
	}

	public long getPublicQdnPublishMaxSize() {
		return this.publicQdnPublishMaxSize;
	}

	public long getPublicQdnPublishChunkMaxSize() {
		return this.publicQdnPublishChunkMaxSize;
	}

	public int getPublicQdnPublishChunkSessionLimit() {
		return this.publicQdnPublishChunkSessionLimit;
	}

	public int getDataStorageSizeCalculationHour() {
		return dataStorageSizeCalculationHour;
	}

	public int getDataStorageSizeCalculationFrequency() {
		return dataStorageSizeCalculationFrequency;
	}

	public boolean isQDNAuthBypassEnabled() {
		if (this.gatewayEnabled) {
			// We must always bypass QDN authentication in gateway mode, in order for it to function properly
			return true;
		}
		return this.qdnAuthBypassEnabled;
	}

	public Integer getMaxThreadsForMessageType(MessageType messageType) {
		if (maxThreadsPerMessageType != null) {
			for (ThreadLimit threadLimit : maxThreadsPerMessageType) {
				if (threadLimit.getMessageType().equals(messageType.name())) {
					return threadLimit.getLimit();
				}
			}
		}
		// No entry, so assume unlimited
		return null;
	}

	public Integer getThreadCountPerMessageTypeWarningThreshold() {
		return this.threadCountPerMessageTypeWarningThreshold;
	}

	public boolean isDbCacheEnabled() {
		return dbCacheEnabled;
	}

	public int getDbCacheThreadPriority() {
		return dbCacheThreadPriority;
	}

	public int getDbCacheFrequency() {
		return dbCacheFrequency;
	}

	public int getNetworkThreadPriority() {
		return networkThreadPriority;
	}

	public int getHandshakeThreadPriority() {
		return handshakeThreadPriority;
	}

	public int getPruningThreadPriority() {
		return pruningThreadPriority;
	}

	public int getSynchronizerThreadPriority() {
		return synchronizerThreadPriority;
	}

	public long getArchivingPause() {
		return archivingPause;
	}

	public int getBalanceRecorderPriority() {
		return balanceRecorderPriority;
	}

	public int getBalanceRecorderFrequency() {
		return balanceRecorderFrequency;
	}

	public int getBalanceRecorderCapacity() {
		return balanceRecorderCapacity;
	}

	public boolean isBalanceRecorderEnabled() {
		return balanceRecorderEnabled;
	}

	public long getMinimumBalanceRecording() {
		return minimumBalanceRecording;
	}

	public long getTopBalanceLoggingLimit() {
		return topBalanceLoggingLimit;
	}

	public int getBalanceRecorderRollbackAllowance() {
		return balanceRecorderRollbackAllowance;
	}

	public boolean isRewardRecordingOnly() {
		return rewardRecordingOnly;
	}

	public boolean isConnectionPoolMonitorEnabled() {
		return connectionPoolMonitorEnabled;
	}

	public int getBuildArbitraryResourcesBatchSize() {
		return buildArbitraryResourcesBatchSize;
	}

	public int getArbitraryIndexingPriority() {
		return arbitraryIndexingPriority;
	}

	public int getArbitraryIndexingFrequency() {
		return arbitraryIndexingFrequency;
	}

	public boolean isRebuildArbitraryResourceCacheTaskEnabled() {
		return rebuildArbitraryResourceCacheTaskEnabled;
	}

	public int getRebuildArbitraryResourceCacheTaskDelay() {
		return rebuildArbitraryResourceCacheTaskDelay;
	}

	public int getRebuildArbitraryResourceCacheTaskPeriod() {
		return rebuildArbitraryResourceCacheTaskPeriod;
	}

	public int getElectrumThreadCount() {
		return electrumThreadCount;
	}

	public boolean isPlaintextElectrumServersAllowed() {
		return this.allowPlaintextElectrumServers;
	}

	public org.qortium.crypto.ElectrumSSLSocketFactory.TrustMode getElectrumTlsTrustMode() {
		if (this.electrumTlsTrustMode == null)
			return org.qortium.crypto.ElectrumSSLSocketFactory.TrustMode.TOFU;

		try {
			return org.qortium.crypto.ElectrumSSLSocketFactory.TrustMode.valueOf(this.electrumTlsTrustMode.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			return org.qortium.crypto.ElectrumSSLSocketFactory.TrustMode.TOFU;
		}
	}

	public boolean isHostMonitorEnabled() {
		return hostMonitorEnabled;
	}
}
