package com.finnomo.mw.grpc.config;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.54.1)",
    comments = "Source: RegulatoryRequestStepRepositoryService.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class RegulatoryRequestStepRepositoryServiceGrpc {

  private RegulatoryRequestStepRepositoryServiceGrpc() {}

  public static final String SERVICE_NAME = "com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest,
      com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse> getSaveMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "save",
      requestType = com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest.class,
      responseType = com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest,
      com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse> getSaveMethod() {
    io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest, com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse> getSaveMethod;
    if ((getSaveMethod = RegulatoryRequestStepRepositoryServiceGrpc.getSaveMethod) == null) {
      synchronized (RegulatoryRequestStepRepositoryServiceGrpc.class) {
        if ((getSaveMethod = RegulatoryRequestStepRepositoryServiceGrpc.getSaveMethod) == null) {
          RegulatoryRequestStepRepositoryServiceGrpc.getSaveMethod = getSaveMethod =
              io.grpc.MethodDescriptor.<com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest, com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "save"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse.getDefaultInstance()))
              .setSchemaDescriptor(new RegulatoryRequestStepRepositoryServiceMethodDescriptorSupplier("save"))
              .build();
        }
      }
    }
    return getSaveMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest,
      com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse> getSaveAndFlushMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "saveAndFlush",
      requestType = com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest.class,
      responseType = com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest,
      com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse> getSaveAndFlushMethod() {
    io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest, com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse> getSaveAndFlushMethod;
    if ((getSaveAndFlushMethod = RegulatoryRequestStepRepositoryServiceGrpc.getSaveAndFlushMethod) == null) {
      synchronized (RegulatoryRequestStepRepositoryServiceGrpc.class) {
        if ((getSaveAndFlushMethod = RegulatoryRequestStepRepositoryServiceGrpc.getSaveAndFlushMethod) == null) {
          RegulatoryRequestStepRepositoryServiceGrpc.getSaveAndFlushMethod = getSaveAndFlushMethod =
              io.grpc.MethodDescriptor.<com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest, com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "saveAndFlush"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse.getDefaultInstance()))
              .setSchemaDescriptor(new RegulatoryRequestStepRepositoryServiceMethodDescriptorSupplier("saveAndFlush"))
              .build();
        }
      }
    }
    return getSaveAndFlushMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static RegulatoryRequestStepRepositoryServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<RegulatoryRequestStepRepositoryServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<RegulatoryRequestStepRepositoryServiceStub>() {
        @java.lang.Override
        public RegulatoryRequestStepRepositoryServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new RegulatoryRequestStepRepositoryServiceStub(channel, callOptions);
        }
      };
    return RegulatoryRequestStepRepositoryServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static RegulatoryRequestStepRepositoryServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<RegulatoryRequestStepRepositoryServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<RegulatoryRequestStepRepositoryServiceBlockingStub>() {
        @java.lang.Override
        public RegulatoryRequestStepRepositoryServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new RegulatoryRequestStepRepositoryServiceBlockingStub(channel, callOptions);
        }
      };
    return RegulatoryRequestStepRepositoryServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static RegulatoryRequestStepRepositoryServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<RegulatoryRequestStepRepositoryServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<RegulatoryRequestStepRepositoryServiceFutureStub>() {
        @java.lang.Override
        public RegulatoryRequestStepRepositoryServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new RegulatoryRequestStepRepositoryServiceFutureStub(channel, callOptions);
        }
      };
    return RegulatoryRequestStepRepositoryServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void save(com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSaveMethod(), responseObserver);
    }

    /**
     */
    default void saveAndFlush(com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSaveAndFlushMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service RegulatoryRequestStepRepositoryService.
   */
  public static abstract class RegulatoryRequestStepRepositoryServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return RegulatoryRequestStepRepositoryServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service RegulatoryRequestStepRepositoryService.
   */
  public static final class RegulatoryRequestStepRepositoryServiceStub
      extends io.grpc.stub.AbstractAsyncStub<RegulatoryRequestStepRepositoryServiceStub> {
    private RegulatoryRequestStepRepositoryServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected RegulatoryRequestStepRepositoryServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new RegulatoryRequestStepRepositoryServiceStub(channel, callOptions);
    }

    /**
     */
    public void save(com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSaveMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void saveAndFlush(com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSaveAndFlushMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service RegulatoryRequestStepRepositoryService.
   */
  public static final class RegulatoryRequestStepRepositoryServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<RegulatoryRequestStepRepositoryServiceBlockingStub> {
    private RegulatoryRequestStepRepositoryServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected RegulatoryRequestStepRepositoryServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new RegulatoryRequestStepRepositoryServiceBlockingStub(channel, callOptions);
    }

    /**
     */
    public com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse save(com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSaveMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse saveAndFlush(com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSaveAndFlushMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service RegulatoryRequestStepRepositoryService.
   */
  public static final class RegulatoryRequestStepRepositoryServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<RegulatoryRequestStepRepositoryServiceFutureStub> {
    private RegulatoryRequestStepRepositoryServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected RegulatoryRequestStepRepositoryServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new RegulatoryRequestStepRepositoryServiceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse> save(
        com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSaveMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse> saveAndFlush(
        com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSaveAndFlushMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_SAVE = 0;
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
        case METHODID_SAVE:
          serviceImpl.save((com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest) request,
              (io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse>) responseObserver);
          break;
        case METHODID_SAVE_AND_FLUSH:
          serviceImpl.saveAndFlush((com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest) request,
              (io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse>) responseObserver);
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
          getSaveMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest,
              com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse>(
                service, METHODID_SAVE)))
        .addMethod(
          getSaveAndFlushMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepRequest,
              com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.RegulatoryRequestStepResponse>(
                service, METHODID_SAVE_AND_FLUSH)))
        .build();
  }

  private static abstract class RegulatoryRequestStepRepositoryServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    RegulatoryRequestStepRepositoryServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.finnomo.mw.grpc.config.RegulatoryRequestStepRepositoryServiceOuterClass.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("RegulatoryRequestStepRepositoryService");
    }
  }

  private static final class RegulatoryRequestStepRepositoryServiceFileDescriptorSupplier
      extends RegulatoryRequestStepRepositoryServiceBaseDescriptorSupplier {
    RegulatoryRequestStepRepositoryServiceFileDescriptorSupplier() {}
  }

  private static final class RegulatoryRequestStepRepositoryServiceMethodDescriptorSupplier
      extends RegulatoryRequestStepRepositoryServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    RegulatoryRequestStepRepositoryServiceMethodDescriptorSupplier(String methodName) {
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
      synchronized (RegulatoryRequestStepRepositoryServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new RegulatoryRequestStepRepositoryServiceFileDescriptorSupplier())
              .addMethod(getSaveMethod())
              .addMethod(getSaveAndFlushMethod())
              .build();
        }
      }
    }
    return result;
  }
}
