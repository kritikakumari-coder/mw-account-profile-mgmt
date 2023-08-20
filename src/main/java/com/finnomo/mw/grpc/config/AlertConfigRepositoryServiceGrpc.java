package com.finnomo.mw.grpc.config;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.54.1)",
    comments = "Source: AlertConfig.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class AlertConfigRepositoryServiceGrpc {

  private AlertConfigRepositoryServiceGrpc() {}

  public static final String SERVICE_NAME = "com.finnomo.mw.grpc.config.AlertConfigRepositoryService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest,
      com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse> getFindByWalletIdMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "findByWalletId",
      requestType = com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest.class,
      responseType = com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest,
      com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse> getFindByWalletIdMethod() {
    io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest, com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse> getFindByWalletIdMethod;
    if ((getFindByWalletIdMethod = AlertConfigRepositoryServiceGrpc.getFindByWalletIdMethod) == null) {
      synchronized (AlertConfigRepositoryServiceGrpc.class) {
        if ((getFindByWalletIdMethod = AlertConfigRepositoryServiceGrpc.getFindByWalletIdMethod) == null) {
          AlertConfigRepositoryServiceGrpc.getFindByWalletIdMethod = getFindByWalletIdMethod =
              io.grpc.MethodDescriptor.<com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest, com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "findByWalletId"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse.getDefaultInstance()))
              .setSchemaDescriptor(new AlertConfigRepositoryServiceMethodDescriptorSupplier("findByWalletId"))
              .build();
        }
      }
    }
    return getFindByWalletIdMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest,
      com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse> getSaveAndFlushMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "saveAndFlush",
      requestType = com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest.class,
      responseType = com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest,
      com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse> getSaveAndFlushMethod() {
    io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest, com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse> getSaveAndFlushMethod;
    if ((getSaveAndFlushMethod = AlertConfigRepositoryServiceGrpc.getSaveAndFlushMethod) == null) {
      synchronized (AlertConfigRepositoryServiceGrpc.class) {
        if ((getSaveAndFlushMethod = AlertConfigRepositoryServiceGrpc.getSaveAndFlushMethod) == null) {
          AlertConfigRepositoryServiceGrpc.getSaveAndFlushMethod = getSaveAndFlushMethod =
              io.grpc.MethodDescriptor.<com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest, com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "saveAndFlush"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse.getDefaultInstance()))
              .setSchemaDescriptor(new AlertConfigRepositoryServiceMethodDescriptorSupplier("saveAndFlush"))
              .build();
        }
      }
    }
    return getSaveAndFlushMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static AlertConfigRepositoryServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<AlertConfigRepositoryServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<AlertConfigRepositoryServiceStub>() {
        @java.lang.Override
        public AlertConfigRepositoryServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new AlertConfigRepositoryServiceStub(channel, callOptions);
        }
      };
    return AlertConfigRepositoryServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static AlertConfigRepositoryServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<AlertConfigRepositoryServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<AlertConfigRepositoryServiceBlockingStub>() {
        @java.lang.Override
        public AlertConfigRepositoryServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new AlertConfigRepositoryServiceBlockingStub(channel, callOptions);
        }
      };
    return AlertConfigRepositoryServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static AlertConfigRepositoryServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<AlertConfigRepositoryServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<AlertConfigRepositoryServiceFutureStub>() {
        @java.lang.Override
        public AlertConfigRepositoryServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new AlertConfigRepositoryServiceFutureStub(channel, callOptions);
        }
      };
    return AlertConfigRepositoryServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void findByWalletId(com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getFindByWalletIdMethod(), responseObserver);
    }

    /**
     */
    default void saveAndFlush(com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSaveAndFlushMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service AlertConfigRepositoryService.
   */
  public static abstract class AlertConfigRepositoryServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return AlertConfigRepositoryServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service AlertConfigRepositoryService.
   */
  public static final class AlertConfigRepositoryServiceStub
      extends io.grpc.stub.AbstractAsyncStub<AlertConfigRepositoryServiceStub> {
    private AlertConfigRepositoryServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected AlertConfigRepositoryServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new AlertConfigRepositoryServiceStub(channel, callOptions);
    }

    /**
     */
    public void findByWalletId(com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getFindByWalletIdMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void saveAndFlush(com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSaveAndFlushMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service AlertConfigRepositoryService.
   */
  public static final class AlertConfigRepositoryServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<AlertConfigRepositoryServiceBlockingStub> {
    private AlertConfigRepositoryServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected AlertConfigRepositoryServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new AlertConfigRepositoryServiceBlockingStub(channel, callOptions);
    }

    /**
     */
    public com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse findByWalletId(com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getFindByWalletIdMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse saveAndFlush(com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSaveAndFlushMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service AlertConfigRepositoryService.
   */
  public static final class AlertConfigRepositoryServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<AlertConfigRepositoryServiceFutureStub> {
    private AlertConfigRepositoryServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected AlertConfigRepositoryServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new AlertConfigRepositoryServiceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse> findByWalletId(
        com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getFindByWalletIdMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse> saveAndFlush(
        com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSaveAndFlushMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_FIND_BY_WALLET_ID = 0;
  private static final int METHODID_SAVE_AND_FLUSH = 1;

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
        case METHODID_FIND_BY_WALLET_ID:
          serviceImpl.findByWalletId((com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest) request,
              (io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse>) responseObserver);
          break;
        case METHODID_SAVE_AND_FLUSH:
          serviceImpl.saveAndFlush((com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest) request,
              (io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse>) responseObserver);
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
          getFindByWalletIdMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest,
              com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse>(
                service, METHODID_FIND_BY_WALLET_ID)))
        .addMethod(
          getSaveAndFlushMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.finnomo.mw.grpc.config.AlertConfig.AlertConfigRequest,
              com.finnomo.mw.grpc.config.AlertConfig.AlertConfigResponse>(
                service, METHODID_SAVE_AND_FLUSH)))
        .build();
  }

  private static abstract class AlertConfigRepositoryServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    AlertConfigRepositoryServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.finnomo.mw.grpc.config.AlertConfig.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("AlertConfigRepositoryService");
    }
  }

  private static final class AlertConfigRepositoryServiceFileDescriptorSupplier
      extends AlertConfigRepositoryServiceBaseDescriptorSupplier {
    AlertConfigRepositoryServiceFileDescriptorSupplier() {}
  }

  private static final class AlertConfigRepositoryServiceMethodDescriptorSupplier
      extends AlertConfigRepositoryServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    AlertConfigRepositoryServiceMethodDescriptorSupplier(String methodName) {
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
      synchronized (AlertConfigRepositoryServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new AlertConfigRepositoryServiceFileDescriptorSupplier())
              .addMethod(getFindByWalletIdMethod())
              .addMethod(getSaveAndFlushMethod())
              .build();
        }
      }
    }
    return result;
  }
}
