package org.qortium.network.upnp;

import org.apache.commons.lang3.reflect.FieldUtils;
import org.jupnp.UpnpServiceImpl;
import org.jupnp.model.action.ActionInvocation;
import org.jupnp.model.meta.Action;
import org.jupnp.model.meta.ActionArgument;
import org.jupnp.model.meta.RemoteService;
import org.jupnp.model.meta.StateVariable;
import org.jupnp.model.meta.StateVariableTypeDetails;
import org.jupnp.model.types.Datatype;
import org.jupnp.model.types.UDAServiceId;
import org.jupnp.model.types.UDAServiceType;
import org.jupnp.model.types.UnsignedIntegerFourBytes;
import org.jupnp.model.types.UnsignedIntegerTwoBytes;
import org.jupnp.registry.Registry;
import org.jupnp.transport.TransportConfiguration;
import org.junit.Test;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.util.List;
import java.util.ServiceLoader;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class JupnpTransportTests {

	// The mapper can compile with jUPnP 4 and no transport. Exercise the runtime
	// lookup without starting discovery or asking a real router for a mapping.
	@Test
	public void defaultConfigurationUsesOnlyJetty12() {
		List<String> providers = ServiceLoader.load(TransportConfiguration.class).stream()
				.map(provider -> provider.type().getName())
				.toList();
		assertEquals(List.of("org.jupnp.transport.jetty12.Jetty12TransportConfiguration"), providers);

		var configuration = JupnpPortMapper.createService().getConfiguration();
		assertNotNull(configuration);
		try {
			var client = configuration.createStreamClient();
			try {
				assertEquals("org.jupnp.transport.jetty12", client.getClass().getPackageName());
			} finally {
				client.stop();
			}
		} finally {
			configuration.shutdown();
		}
	}

	@Test
	public void transportLogsThroughLog4j() {
		assertEquals("org.apache.logging.slf4j.Log4jLoggerFactory", LoggerFactory.getILoggerFactory().getClass().getName());
	}

	@Test
	public void mappingActionsUseTheRoutersUnsignedTypes() throws Exception {
		RemoteService wan = wanService();
		var add = new ActionInvocation<>(wan.getAction("AddPortMapping"));
		var delete = new ActionInvocation<>(wan.getAction("DeletePortMapping"));

		JupnpPortMapper.setAddMappingInputs(add, 65535, "192.0.2.10", "test");
		JupnpPortMapper.setMappingKey(delete, 65535);

		for (var action : List.of(add, delete)) {
			assertEquals(new UnsignedIntegerTwoBytes(65535), action.getInput("NewExternalPort").getValue());
			assertEquals("TCP", action.getInput("NewProtocol").getValue());
		}
		assertEquals(new UnsignedIntegerTwoBytes(65535), add.getInput("NewInternalPort").getValue());
		assertEquals(new UnsignedIntegerFourBytes(0), add.getInput("NewLeaseDuration").getValue());
	}

	@Test
	public void refusedMappingDoesNotTriggerADeleteDuringShutdown() throws Exception {
		// Keep the singleton and real network untouched.
		var constructor = JupnpPortMapper.class.getDeclaredConstructor();
		constructor.setAccessible(true);
		var mapper = constructor.newInstance();
		var service = new UpnpServiceImpl() {
			@Override
			public Registry getRegistry() {
				throw new AssertionError("Unexpected router lookup for an unmapped port");
			}
		};
		FieldUtils.writeField(mapper, "upnpService", service, true);

		mapper.closeTcpPort(28202);
		assertNull(FieldUtils.readField(mapper, "upnpService", true));
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static RemoteService wanService() throws Exception {
		String[] names = { "NewRemoteHost", "NewExternalPort", "NewProtocol", "NewInternalPort",
				"NewInternalClient", "NewEnabled", "NewPortMappingDescription", "NewLeaseDuration" };
		StateVariable[] variables = new StateVariable[names.length];
		ActionArgument[] add = new ActionArgument[names.length];
		ActionArgument[] delete = new ActionArgument[3];
		for (int i = 0; i < names.length; i++) {
			String name = names[i];
			var type = switch (name) {
				case "NewExternalPort", "NewInternalPort" -> Datatype.Builtin.UI2;
				case "NewLeaseDuration" -> Datatype.Builtin.UI4;
				case "NewEnabled" -> Datatype.Builtin.BOOLEAN;
				default -> Datatype.Builtin.STRING;
			};
			variables[i] = new StateVariable<>(name, new StateVariableTypeDetails(type.getDatatype()));
			add[i] = new ActionArgument<>(name, name, ActionArgument.Direction.IN);
			if (i < delete.length)
				delete[i] = new ActionArgument<>(name, name, ActionArgument.Direction.IN);
		}
		Action[] actions = { new Action<>("AddPortMapping", add), new Action<>("DeletePortMapping", delete) };
		return new RemoteService(new UDAServiceType("WANIPConnection", 1), new UDAServiceId("WANIPConn1"),
				URI.create("/wan.xml"), URI.create("/control"), URI.create("/events"), actions, variables);
	}
}
