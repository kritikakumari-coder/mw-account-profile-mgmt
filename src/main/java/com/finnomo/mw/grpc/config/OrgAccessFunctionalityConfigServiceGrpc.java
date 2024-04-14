package com.finnomo.mw.grpc.config;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(value = "by gRPC proto compiler (version 1.54.1)", comments = "Source: OrgAccessFunctionalityConfig.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class OrgAccessFunctionalityConfigServiceGrpc {

	private OrgAccessFunctionalityConfigServiceGrpc() {
	}

	public static final String SERVICE_NAME = "com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfigService";

	// Static method descriptors that strictly reflect the proto.
	private static volatile io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigRequest, com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigResponse> getFindFirstByOrganizationCodeAndIsActiveAndTicketStatusMethod;

	@io.grpc.stub.annotations.RpcMethod(fullMethodName = SERVICE_NAME + '/'
			+ "findFirstByOrganizationCodeAndIsActiveAndTicketStatus", requestType = com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigRequest.class, responseType = com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigResponse.class, methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
	public static io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigRequest, com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigResponse> getFindFirstByOrganizationCodeAndIsActiveAndTicketStatusMethod() {
		io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigRequest, com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigResponse> getFindFirstByOrganizationCodeAndIsActiveAndTicketStatusMethod;
		if ((getFindFirstByOrganizationCodeAndIsActiveAndTicketStatusMethod = OrgAccessFunctionalityConfigServiceGrpc.getFindFirstByOrganizationCodeAndIsActiveAndTicketStatusMethod) == null) {
			synchronized (OrgAccessFunctionalityConfigServiceGrpc.class) {
				if ((getFindFirstByOrganizationCodeAndIsActiveAndTicketStatusMethod = OrgAccessFunctionalityConfigServiceGrpc.getFindFirstByOrganizationCodeAndIsActiveAndTicketStatusMethod) == null) {
					OrgAccessFunctionalityConfigServiceGrpc.getFindFirstByOrganizationCodeAndIsActiveAndTicketStatusMethod = getFindFirstByOrganizationCodeAndIsActiveAndTicketStatusMethod = io.grpc.MethodDescriptor.<com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigRequest, com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigResponse>newBuilder()
							.setType(io.grpc.MethodDescriptor.MethodType.UNARY)
							.setFullMethodName(generateFullMethodName(SERVICE_NAME,
									"findFirstByOrganizationCodeAndIsActiveAndTicketStatus"))
							.setSampledToLocalTracing(true)
							.setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
									com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigRequest
											.getDefaultInstance()))
							.setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
									com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigResponse
											.getDefaultInstance()))
							.setSchemaDescriptor(new OrgAccessFunctionalityConfigServiceMethodDescriptorSupplier(
									"findFirstByOrganizationCodeAndIsActiveAndTicketStatus"))
							.build();
				}
			}
		}
		return getFindFirstByOrganizationCodeAndIsActiveAndTicketStatusMethod;
	}

	/**
	 * Creates a new async stub that supports all call types for the service
	 */
	public static OrgAccessFunctionalityConfigServiceStub newStub(io.grpc.Channel channel) {
		io.grpc.stub.AbstractStub.StubFactory<OrgAccessFunctionalityConfigServiceStub> factory = new io.grpc.stub.AbstractStub.StubFactory<OrgAccessFunctionalityConfigServiceStub>() {
			@java.lang.Override
			public OrgAccessFunctionalityConfigServiceStub newStub(io.grpc.Channel channel,
					io.grpc.CallOptions callOptions) {
				return new OrgAccessFunctionalityConfigServiceStub(channel, callOptions);
			}
		};
		return OrgAccessFunctionalityConfigServiceStub.newStub(factory, channel);
	}

	/**
	 * Creates a new blocking-style stub that supports unary and streaming output
	 * calls on the service
	 */
	public static OrgAccessFunctionalityConfigServiceBlockingStub newBlockingStub(io.grpc.Channel channel) {
		io.grpc.stub.AbstractStub.StubFactory<OrgAccessFunctionalityConfigServiceBlockingStub> factory = new io.grpc.stub.AbstractStub.StubFactory<OrgAccessFunctionalityConfigServiceBlockingStub>() {
			@java.lang.Override
			public OrgAccessFunctionalityConfigServiceBlockingStub newStub(io.grpc.Channel channel,
					io.grpc.CallOptions callOptions) {
				return new OrgAccessFunctionalityConfigServiceBlockingStub(channel, callOptions);
			}
		};
		return OrgAccessFunctionalityConfigServiceBlockingStub.newStub(factory, channel);
	}

	/**
	 * Creates a new ListenableFuture-style stub that supports unary calls on the
	 * service
	 */
	public static OrgAccessFunctionalityConfigServiceFutureStub newFutureStub(io.grpc.Channel channel) {
		io.grpc.stub.AbstractStub.StubFactory<OrgAccessFunctionalityConfigServiceFutureStub> factory = new io.grpc.stub.AbstractStub.StubFactory<OrgAccessFunctionalityConfigServiceFutureStub>() {
			@java.lang.Override
			public OrgAccessFunctionalityConfigServiceFutureStub newStub(io.grpc.Channel channel,
					io.grpc.CallOptions callOptions) {
				return new OrgAccessFunctionalityConfigServiceFutureStub(channel, callOptions);
			}
		};
		return OrgAccessFunctionalityConfigServiceFutureStub.newStub(factory, channel);
	}

	/**
	 */
	public interface AsyncService {

		/**
		 */
		default void findFirstByOrganizationCodeAndIsActiveAndTicketStatus(
				com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigRequest request,
				io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigResponse> responseObserver) {
			io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(
					getFindFirstByOrganizationCodeAndIsActiveAndTicketStatusMethod(), responseObserver);
		}
	}

	/**
	 * Base class for the server implementation of the service
	 * OrgAccessFunctionalityConfigService.
	 */
	public static abstract class OrgAccessFunctionalityConfigServiceImplBase
			implements io.grpc.BindableService, AsyncService {

		@java.lang.Override
		public final io.grpc.ServerServiceDefinition bindService() {
			return OrgAccessFunctionalityConfigServiceGrpc.bindService(this);
		}
	}

	/**
	 * A stub to allow clients to do asynchronous rpc calls to service
	 * OrgAccessFunctionalityConfigService.
	 */
	public static final class OrgAccessFunctionalityConfigServiceStub
			extends io.grpc.stub.AbstractAsyncStub<OrgAccessFunctionalityConfigServiceStub> {
		private OrgAccessFunctionalityConfigServiceStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
			super(channel, callOptions);
		}

		@java.lang.Override
		protected OrgAccessFunctionalityConfigServiceStub build(io.grpc.Channel channel,
				io.grpc.CallOptions callOptions) {
			return new OrgAccessFunctionalityConfigServiceStub(channel, callOptions);
		}

		/**
		 */
		public void findFirstByOrganizationCodeAndIsActiveAndTicketStatus(
				com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigRequest request,
				io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigResponse> responseObserver) {
			io.grpc.stub.ClientCalls.asyncUnaryCall(getChannel()
					.newCall(getFindFirstByOrganizationCodeAndIsActiveAndTicketStatusMethod(), getCallOptions()),
					request, responseObserver);
		}
	}

	/**
	 * A stub to allow clients to do synchronous rpc calls to service
	 * OrgAccessFunctionalityConfigService.
	 */
	public static final class OrgAccessFunctionalityConfigServiceBlockingStub
			extends io.grpc.stub.AbstractBlockingStub<OrgAccessFunctionalityConfigServiceBlockingStub> {
		private OrgAccessFunctionalityConfigServiceBlockingStub(io.grpc.Channel channel,
				io.grpc.CallOptions callOptions) {
			super(channel, callOptions);
		}

		@java.lang.Override
		protected OrgAccessFunctionalityConfigServiceBlockingStub build(io.grpc.Channel channel,
				io.grpc.CallOptions callOptions) {
			return new OrgAccessFunctionalityConfigServiceBlockingStub(channel, callOptions);
		}

		/**
		 */
		public com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigResponse findFirstByOrganizationCodeAndIsActiveAndTicketStatus(
				com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigRequest request) {
			return io.grpc.stub.ClientCalls.blockingUnaryCall(getChannel(),
					getFindFirstByOrganizationCodeAndIsActiveAndTicketStatusMethod(), getCallOptions(), request);
		}
	}

	/**
	 * A stub to allow clients to do ListenableFuture-style rpc calls to service
	 * OrgAccessFunctionalityConfigService.
	 */
	public static final class OrgAccessFunctionalityConfigServiceFutureStub
			extends io.grpc.stub.AbstractFutureStub<OrgAccessFunctionalityConfigServiceFutureStub> {
		private OrgAccessFunctionalityConfigServiceFutureStub(io.grpc.Channel channel,
				io.grpc.CallOptions callOptions) {
			super(channel, callOptions);
		}

		@java.lang.Override
		protected OrgAccessFunctionalityConfigServiceFutureStub build(io.grpc.Channel channel,
				io.grpc.CallOptions callOptions) {
			return new OrgAccessFunctionalityConfigServiceFutureStub(channel, callOptions);
		}

		/**
		 */
		public com.google.common.util.concurrent.ListenableFuture<com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigResponse> findFirstByOrganizationCodeAndIsActiveAndTicketStatus(
				com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigRequest request) {
			return io.grpc.stub.ClientCalls.futureUnaryCall(getChannel().newCall(
					getFindFirstByOrganizationCodeAndIsActiveAndTicketStatusMethod(), getCallOptions()), request);
		}
	}

	private static final int METHODID_FIND_FIRST_BY_ORGANIZATION_CODE_AND_IS_ACTIVE_AND_TICKET_STATUS = 0;

	private static final class MethodHandlers<Req, Resp> implements io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
			io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
			io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
			io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
		private final AsyncService serviceImpl;
		private final int methodId;

		MethodHandlers(AsyncService serviceImpl, int methodId) {
			this.serviceImpl = serviceImpl;
			this.methodId = methodId;
		}

		@java.lang.Override
		@java.lang.SuppressWarnings("unchecked")
		public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
			switch (methodId) {
			case METHODID_FIND_FIRST_BY_ORGANIZATION_CODE_AND_IS_ACTIVE_AND_TICKET_STATUS:
				serviceImpl.findFirstByOrganizationCodeAndIsActiveAndTicketStatus(
						(com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigRequest) request,
						(io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigResponse>) responseObserver);
				break;
			default:
				throw new AssertionError();
			}
		}

		@java.lang.Override
		@java.lang.SuppressWarnings("unchecked")
		public io.grpc.stub.StreamObserver<Req> invoke(io.grpc.stub.StreamObserver<Resp> responseObserver) {
			switch (methodId) {
			default:
				throw new AssertionError();
			}
		}
	}

	public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
		return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor()).addMethod(
				getFindFirstByOrganizationCodeAndIsActiveAndTicketStatusMethod(),
				io.grpc.stub.ServerCalls.asyncUnaryCall(
						new MethodHandlers<com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigRequest, com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.OrgAccessFunctionalityConfigResponse>(
								service, METHODID_FIND_FIRST_BY_ORGANIZATION_CODE_AND_IS_ACTIVE_AND_TICKET_STATUS)))
				.build();
	}

	private static abstract class OrgAccessFunctionalityConfigServiceBaseDescriptorSupplier
			implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
		OrgAccessFunctionalityConfigServiceBaseDescriptorSupplier() {
		}

		@java.lang.Override
		public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
			return com.finnomo.mw.grpc.config.OrgAccessFunctionalityConfig.getDescriptor();
		}

		@java.lang.Override
		public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
			return getFileDescriptor().findServiceByName("OrgAccessFunctionalityConfigService");
		}
	}

	private static final class OrgAccessFunctionalityConfigServiceFileDescriptorSupplier
			extends OrgAccessFunctionalityConfigServiceBaseDescriptorSupplier {
		OrgAccessFunctionalityConfigServiceFileDescriptorSupplier() {
		}
	}

	private static final class OrgAccessFunctionalityConfigServiceMethodDescriptorSupplier
			extends OrgAccessFunctionalityConfigServiceBaseDescriptorSupplier
			implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
		private final String methodName;

		OrgAccessFunctionalityConfigServiceMethodDescriptorSupplier(String methodName) {
			this.methodName = methodName;
		}

		@java.lang.Override
		public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
			return getServiceDescriptor().findMethodByName(methodName);
		}
	}

	private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

	public static io.grpc.ServiceDescriptor getServiceDescriptor() {
		io.grpc.ServiceDescriptor result = serviceDescriptor;
		if (result == null) {
			synchronized (OrgAccessFunctionalityConfigServiceGrpc.class) {
				result = serviceDescriptor;
				if (result == null) {
					serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
							.setSchemaDescriptor(new OrgAccessFunctionalityConfigServiceFileDescriptorSupplier())
							.addMethod(getFindFirstByOrganizationCodeAndIsActiveAndTicketStatusMethod()).build();
				}
			}
		}
		return result;
	}
}
