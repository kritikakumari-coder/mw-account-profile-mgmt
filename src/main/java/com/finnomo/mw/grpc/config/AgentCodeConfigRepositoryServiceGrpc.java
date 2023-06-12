package com.finnomo.mw.grpc.config;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.54.1)",
    comments = "Source: AgentCodeConfigRepository.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class AgentCodeConfigRepositoryServiceGrpc {

  private AgentCodeConfigRepositoryServiceGrpc() {}

  public static final String SERVICE_NAME = "com.finnomo.mw.grpc.config.AgentCodeConfigRepositoryService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigRequest,
      com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigResponse> getFindByAgentTypeMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "findByAgentType",
      requestType = com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigRequest.class,
      responseType = com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigRequest,
      com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigResponse> getFindByAgentTypeMethod() {
    io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigRequest, com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigResponse> getFindByAgentTypeMethod;
    if ((getFindByAgentTypeMethod = AgentCodeConfigRepositoryServiceGrpc.getFindByAgentTypeMethod) == null) {
      synchronized (AgentCodeConfigRepositoryServiceGrpc.class) {
        if ((getFindByAgentTypeMethod = AgentCodeConfigRepositoryServiceGrpc.getFindByAgentTypeMethod) == null) {
          AgentCodeConfigRepositoryServiceGrpc.getFindByAgentTypeMethod = getFindByAgentTypeMethod =
              io.grpc.MethodDescriptor.<com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigRequest, com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "findByAgentType"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigResponse.getDefaultInstance()))
              .setSchemaDescriptor(new AgentCodeConfigRepositoryServiceMethodDescriptorSupplier("findByAgentType"))
              .build();
        }
      }
    }
    return getFindByAgentTypeMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static AgentCodeConfigRepositoryServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<AgentCodeConfigRepositoryServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<AgentCodeConfigRepositoryServiceStub>() {
        @java.lang.Override
        public AgentCodeConfigRepositoryServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new AgentCodeConfigRepositoryServiceStub(channel, callOptions);
        }
      };
    return AgentCodeConfigRepositoryServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static AgentCodeConfigRepositoryServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<AgentCodeConfigRepositoryServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<AgentCodeConfigRepositoryServiceBlockingStub>() {
        @java.lang.Override
        public AgentCodeConfigRepositoryServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new AgentCodeConfigRepositoryServiceBlockingStub(channel, callOptions);
        }
      };
    return AgentCodeConfigRepositoryServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static AgentCodeConfigRepositoryServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<AgentCodeConfigRepositoryServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<AgentCodeConfigRepositoryServiceFutureStub>() {
        @java.lang.Override
        public AgentCodeConfigRepositoryServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new AgentCodeConfigRepositoryServiceFutureStub(channel, callOptions);
        }
      };
    return AgentCodeConfigRepositoryServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void findByAgentType(com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getFindByAgentTypeMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service AgentCodeConfigRepositoryService.
   */
  public static abstract class AgentCodeConfigRepositoryServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return AgentCodeConfigRepositoryServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service AgentCodeConfigRepositoryService.
   */
  public static final class AgentCodeConfigRepositoryServiceStub
      extends io.grpc.stub.AbstractAsyncStub<AgentCodeConfigRepositoryServiceStub> {
    private AgentCodeConfigRepositoryServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected AgentCodeConfigRepositoryServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new AgentCodeConfigRepositoryServiceStub(channel, callOptions);
    }

    /**
     */
    public void findByAgentType(com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getFindByAgentTypeMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service AgentCodeConfigRepositoryService.
   */
  public static final class AgentCodeConfigRepositoryServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<AgentCodeConfigRepositoryServiceBlockingStub> {
    private AgentCodeConfigRepositoryServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected AgentCodeConfigRepositoryServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new AgentCodeConfigRepositoryServiceBlockingStub(channel, callOptions);
    }

    /**
     */
    public com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigResponse findByAgentType(com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getFindByAgentTypeMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service AgentCodeConfigRepositoryService.
   */
  public static final class AgentCodeConfigRepositoryServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<AgentCodeConfigRepositoryServiceFutureStub> {
    private AgentCodeConfigRepositoryServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected AgentCodeConfigRepositoryServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new AgentCodeConfigRepositoryServiceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigResponse> findByAgentType(
        com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getFindByAgentTypeMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_FIND_BY_AGENT_TYPE = 0;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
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
        case METHODID_FIND_BY_AGENT_TYPE:
          serviceImpl.findByAgentType((com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigRequest) request,
              (io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigResponse>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
          getFindByAgentTypeMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigRequest,
              com.finnomo.mw.grpc.config.AgentCodeConfigRepository.AgentCodeConfigResponse>(
                service, METHODID_FIND_BY_AGENT_TYPE)))
        .build();
  }

  private static abstract class AgentCodeConfigRepositoryServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    AgentCodeConfigRepositoryServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.finnomo.mw.grpc.config.AgentCodeConfigRepository.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("AgentCodeConfigRepositoryService");
    }
  }

  private static final class AgentCodeConfigRepositoryServiceFileDescriptorSupplier
      extends AgentCodeConfigRepositoryServiceBaseDescriptorSupplier {
    AgentCodeConfigRepositoryServiceFileDescriptorSupplier() {}
  }

  private static final class AgentCodeConfigRepositoryServiceMethodDescriptorSupplier
      extends AgentCodeConfigRepositoryServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    AgentCodeConfigRepositoryServiceMethodDescriptorSupplier(String methodName) {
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
      synchronized (AgentCodeConfigRepositoryServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new AgentCodeConfigRepositoryServiceFileDescriptorSupplier())
              .addMethod(getFindByAgentTypeMethod())
              .build();
        }
      }
    }
    return result;
  }
}
