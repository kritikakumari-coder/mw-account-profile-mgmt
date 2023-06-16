package com.finnomo.mw.grpc.config;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.54.1)",
    comments = "Source: ApiConfigRepositoryService.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class ApiConfigRepositoryServiceGrpc {

  private ApiConfigRepositoryServiceGrpc() {}

  public static final String SERVICE_NAME = "com.finnomo.mw.grpc.config.ApiConfigRepositoryService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest,
      com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse> getFindByTypeMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "findByType",
      requestType = com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest.class,
      responseType = com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest,
      com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse> getFindByTypeMethod() {
    io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest, com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse> getFindByTypeMethod;
    if ((getFindByTypeMethod = ApiConfigRepositoryServiceGrpc.getFindByTypeMethod) == null) {
      synchronized (ApiConfigRepositoryServiceGrpc.class) {
        if ((getFindByTypeMethod = ApiConfigRepositoryServiceGrpc.getFindByTypeMethod) == null) {
          ApiConfigRepositoryServiceGrpc.getFindByTypeMethod = getFindByTypeMethod =
              io.grpc.MethodDescriptor.<com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest, com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "findByType"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse.getDefaultInstance()))
              .setSchemaDescriptor(new ApiConfigRepositoryServiceMethodDescriptorSupplier("findByType"))
              .build();
        }
      }
    }
    return getFindByTypeMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest,
      com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse> getFindByTypeAndSourceSystemAndCampaignNameMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "findByTypeAndSourceSystemAndCampaignName",
      requestType = com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest.class,
      responseType = com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest,
      com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse> getFindByTypeAndSourceSystemAndCampaignNameMethod() {
    io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest, com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse> getFindByTypeAndSourceSystemAndCampaignNameMethod;
    if ((getFindByTypeAndSourceSystemAndCampaignNameMethod = ApiConfigRepositoryServiceGrpc.getFindByTypeAndSourceSystemAndCampaignNameMethod) == null) {
      synchronized (ApiConfigRepositoryServiceGrpc.class) {
        if ((getFindByTypeAndSourceSystemAndCampaignNameMethod = ApiConfigRepositoryServiceGrpc.getFindByTypeAndSourceSystemAndCampaignNameMethod) == null) {
          ApiConfigRepositoryServiceGrpc.getFindByTypeAndSourceSystemAndCampaignNameMethod = getFindByTypeAndSourceSystemAndCampaignNameMethod =
              io.grpc.MethodDescriptor.<com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest, com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "findByTypeAndSourceSystemAndCampaignName"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse.getDefaultInstance()))
              .setSchemaDescriptor(new ApiConfigRepositoryServiceMethodDescriptorSupplier("findByTypeAndSourceSystemAndCampaignName"))
              .build();
        }
      }
    }
    return getFindByTypeAndSourceSystemAndCampaignNameMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static ApiConfigRepositoryServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ApiConfigRepositoryServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ApiConfigRepositoryServiceStub>() {
        @java.lang.Override
        public ApiConfigRepositoryServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ApiConfigRepositoryServiceStub(channel, callOptions);
        }
      };
    return ApiConfigRepositoryServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static ApiConfigRepositoryServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ApiConfigRepositoryServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ApiConfigRepositoryServiceBlockingStub>() {
        @java.lang.Override
        public ApiConfigRepositoryServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ApiConfigRepositoryServiceBlockingStub(channel, callOptions);
        }
      };
    return ApiConfigRepositoryServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static ApiConfigRepositoryServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ApiConfigRepositoryServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ApiConfigRepositoryServiceFutureStub>() {
        @java.lang.Override
        public ApiConfigRepositoryServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ApiConfigRepositoryServiceFutureStub(channel, callOptions);
        }
      };
    return ApiConfigRepositoryServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void findByType(com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getFindByTypeMethod(), responseObserver);
    }

    /**
     */
    default void findByTypeAndSourceSystemAndCampaignName(com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getFindByTypeAndSourceSystemAndCampaignNameMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service ApiConfigRepositoryService.
   */
  public static abstract class ApiConfigRepositoryServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return ApiConfigRepositoryServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service ApiConfigRepositoryService.
   */
  public static final class ApiConfigRepositoryServiceStub
      extends io.grpc.stub.AbstractAsyncStub<ApiConfigRepositoryServiceStub> {
    private ApiConfigRepositoryServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ApiConfigRepositoryServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ApiConfigRepositoryServiceStub(channel, callOptions);
    }

    /**
     */
    public void findByType(com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getFindByTypeMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     */
    public void findByTypeAndSourceSystemAndCampaignName(com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getFindByTypeAndSourceSystemAndCampaignNameMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service ApiConfigRepositoryService.
   */
  public static final class ApiConfigRepositoryServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<ApiConfigRepositoryServiceBlockingStub> {
    private ApiConfigRepositoryServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ApiConfigRepositoryServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ApiConfigRepositoryServiceBlockingStub(channel, callOptions);
    }

    /**
     */
    public com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse findByType(com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getFindByTypeMethod(), getCallOptions(), request);
    }

    /**
     */
    public com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse findByTypeAndSourceSystemAndCampaignName(com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getFindByTypeAndSourceSystemAndCampaignNameMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service ApiConfigRepositoryService.
   */
  public static final class ApiConfigRepositoryServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<ApiConfigRepositoryServiceFutureStub> {
    private ApiConfigRepositoryServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ApiConfigRepositoryServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ApiConfigRepositoryServiceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse> findByType(
        com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getFindByTypeMethod(), getCallOptions()), request);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse> findByTypeAndSourceSystemAndCampaignName(
        com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getFindByTypeAndSourceSystemAndCampaignNameMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_FIND_BY_TYPE = 0;
  private static final int METHODID_FIND_BY_TYPE_AND_SOURCE_SYSTEM_AND_CAMPAIGN_NAME = 1;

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
        case METHODID_FIND_BY_TYPE:
          serviceImpl.findByType((com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest) request,
              (io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse>) responseObserver);
          break;
        case METHODID_FIND_BY_TYPE_AND_SOURCE_SYSTEM_AND_CAMPAIGN_NAME:
          serviceImpl.findByTypeAndSourceSystemAndCampaignName((com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest) request,
              (io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse>) responseObserver);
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
          getFindByTypeMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest,
              com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse>(
                service, METHODID_FIND_BY_TYPE)))
        .addMethod(
          getFindByTypeAndSourceSystemAndCampaignNameMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigRequest,
              com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.ApiConfigResponse>(
                service, METHODID_FIND_BY_TYPE_AND_SOURCE_SYSTEM_AND_CAMPAIGN_NAME)))
        .build();
  }

  private static abstract class ApiConfigRepositoryServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    ApiConfigRepositoryServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.finnomo.mw.grpc.config.ApiConfigRepositoryServiceOuterClass.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("ApiConfigRepositoryService");
    }
  }

  private static final class ApiConfigRepositoryServiceFileDescriptorSupplier
      extends ApiConfigRepositoryServiceBaseDescriptorSupplier {
    ApiConfigRepositoryServiceFileDescriptorSupplier() {}
  }

  private static final class ApiConfigRepositoryServiceMethodDescriptorSupplier
      extends ApiConfigRepositoryServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    ApiConfigRepositoryServiceMethodDescriptorSupplier(String methodName) {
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
      synchronized (ApiConfigRepositoryServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new ApiConfigRepositoryServiceFileDescriptorSupplier())
              .addMethod(getFindByTypeMethod())
              .addMethod(getFindByTypeAndSourceSystemAndCampaignNameMethod())
              .build();
        }
      }
    }
    return result;
  }
}
