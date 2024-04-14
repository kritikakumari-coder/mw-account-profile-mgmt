package com.finnomo.mw.grpc.config;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.54.1)",
    comments = "Source: RestConfigService.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class RestConfigServiceGrpc {

  private RestConfigServiceGrpc() {}

  public static final String SERVICE_NAME = "com.finnomo.mw.grpc.config.RestConfigService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigRequest,
      com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigResponse> getFindByServiceNameMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "findByServiceName",
      requestType = com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigRequest.class,
      responseType = com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigRequest,
      com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigResponse> getFindByServiceNameMethod() {
    io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigRequest, com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigResponse> getFindByServiceNameMethod;
    if ((getFindByServiceNameMethod = RestConfigServiceGrpc.getFindByServiceNameMethod) == null) {
      synchronized (RestConfigServiceGrpc.class) {
        if ((getFindByServiceNameMethod = RestConfigServiceGrpc.getFindByServiceNameMethod) == null) {
          RestConfigServiceGrpc.getFindByServiceNameMethod = getFindByServiceNameMethod =
              io.grpc.MethodDescriptor.<com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigRequest, com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "findByServiceName"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigResponse.getDefaultInstance()))
              .setSchemaDescriptor(new RestConfigServiceMethodDescriptorSupplier("findByServiceName"))
              .build();
        }
      }
    }
    return getFindByServiceNameMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static RestConfigServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<RestConfigServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<RestConfigServiceStub>() {
        @java.lang.Override
        public RestConfigServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new RestConfigServiceStub(channel, callOptions);
        }
      };
    return RestConfigServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static RestConfigServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<RestConfigServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<RestConfigServiceBlockingStub>() {
        @java.lang.Override
        public RestConfigServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new RestConfigServiceBlockingStub(channel, callOptions);
        }
      };
    return RestConfigServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static RestConfigServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<RestConfigServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<RestConfigServiceFutureStub>() {
        @java.lang.Override
        public RestConfigServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new RestConfigServiceFutureStub(channel, callOptions);
        }
      };
    return RestConfigServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void findByServiceName(com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getFindByServiceNameMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service RestConfigService.
   */
  public static abstract class RestConfigServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return RestConfigServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service RestConfigService.
   */
  public static final class RestConfigServiceStub
      extends io.grpc.stub.AbstractAsyncStub<RestConfigServiceStub> {
    private RestConfigServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected RestConfigServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new RestConfigServiceStub(channel, callOptions);
    }

    /**
     */
    public void findByServiceName(com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getFindByServiceNameMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service RestConfigService.
   */
  public static final class RestConfigServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<RestConfigServiceBlockingStub> {
    private RestConfigServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected RestConfigServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new RestConfigServiceBlockingStub(channel, callOptions);
    }

    /**
     */
    public com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigResponse findByServiceName(com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getFindByServiceNameMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service RestConfigService.
   */
  public static final class RestConfigServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<RestConfigServiceFutureStub> {
    private RestConfigServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected RestConfigServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new RestConfigServiceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigResponse> findByServiceName(
        com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getFindByServiceNameMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_FIND_BY_SERVICE_NAME = 0;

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
        case METHODID_FIND_BY_SERVICE_NAME:
          serviceImpl.findByServiceName((com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigRequest) request,
              (io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigResponse>) responseObserver);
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
          getFindByServiceNameMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigRequest,
              com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.RestConfigResponse>(
                service, METHODID_FIND_BY_SERVICE_NAME)))
        .build();
  }

  private static abstract class RestConfigServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    RestConfigServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.finnomo.mw.grpc.config.RestConfigServiceOuterClass.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("RestConfigService");
    }
  }

  private static final class RestConfigServiceFileDescriptorSupplier
      extends RestConfigServiceBaseDescriptorSupplier {
    RestConfigServiceFileDescriptorSupplier() {}
  }

  private static final class RestConfigServiceMethodDescriptorSupplier
      extends RestConfigServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    RestConfigServiceMethodDescriptorSupplier(String methodName) {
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
      synchronized (RestConfigServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new RestConfigServiceFileDescriptorSupplier())
              .addMethod(getFindByServiceNameMethod())
              .build();
        }
      }
    }
    return result;
  }
}
