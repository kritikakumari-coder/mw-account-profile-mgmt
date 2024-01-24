package com.finnomo.mw.grpc.config;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.54.1)",
    comments = "Source: LocationDetailsService.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class LocationDetailsServiceGrpc {

  private LocationDetailsServiceGrpc() {}

  public static final String SERVICE_NAME = "com.finnomo.mw.grpc.config.LocationDetailsService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsRequest,
      com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsResponse> getUpdateLocationDetailsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "updateLocationDetails",
      requestType = com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsRequest.class,
      responseType = com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsRequest,
      com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsResponse> getUpdateLocationDetailsMethod() {
    io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsRequest, com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsResponse> getUpdateLocationDetailsMethod;
    if ((getUpdateLocationDetailsMethod = LocationDetailsServiceGrpc.getUpdateLocationDetailsMethod) == null) {
      synchronized (LocationDetailsServiceGrpc.class) {
        if ((getUpdateLocationDetailsMethod = LocationDetailsServiceGrpc.getUpdateLocationDetailsMethod) == null) {
          LocationDetailsServiceGrpc.getUpdateLocationDetailsMethod = getUpdateLocationDetailsMethod =
              io.grpc.MethodDescriptor.<com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsRequest, com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "updateLocationDetails"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsResponse.getDefaultInstance()))
              .setSchemaDescriptor(new LocationDetailsServiceMethodDescriptorSupplier("updateLocationDetails"))
              .build();
        }
      }
    }
    return getUpdateLocationDetailsMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static LocationDetailsServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<LocationDetailsServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<LocationDetailsServiceStub>() {
        @java.lang.Override
        public LocationDetailsServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new LocationDetailsServiceStub(channel, callOptions);
        }
      };
    return LocationDetailsServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static LocationDetailsServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<LocationDetailsServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<LocationDetailsServiceBlockingStub>() {
        @java.lang.Override
        public LocationDetailsServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new LocationDetailsServiceBlockingStub(channel, callOptions);
        }
      };
    return LocationDetailsServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static LocationDetailsServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<LocationDetailsServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<LocationDetailsServiceFutureStub>() {
        @java.lang.Override
        public LocationDetailsServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new LocationDetailsServiceFutureStub(channel, callOptions);
        }
      };
    return LocationDetailsServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void updateLocationDetails(com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getUpdateLocationDetailsMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service LocationDetailsService.
   */
  public static abstract class LocationDetailsServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return LocationDetailsServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service LocationDetailsService.
   */
  public static final class LocationDetailsServiceStub
      extends io.grpc.stub.AbstractAsyncStub<LocationDetailsServiceStub> {
    private LocationDetailsServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected LocationDetailsServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new LocationDetailsServiceStub(channel, callOptions);
    }

    /**
     */
    public void updateLocationDetails(com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateLocationDetailsMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service LocationDetailsService.
   */
  public static final class LocationDetailsServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<LocationDetailsServiceBlockingStub> {
    private LocationDetailsServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected LocationDetailsServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new LocationDetailsServiceBlockingStub(channel, callOptions);
    }

    /**
     */
    public com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsResponse updateLocationDetails(com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateLocationDetailsMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service LocationDetailsService.
   */
  public static final class LocationDetailsServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<LocationDetailsServiceFutureStub> {
    private LocationDetailsServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected LocationDetailsServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new LocationDetailsServiceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsResponse> updateLocationDetails(
        com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateLocationDetailsMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_UPDATE_LOCATION_DETAILS = 0;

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
        case METHODID_UPDATE_LOCATION_DETAILS:
          serviceImpl.updateLocationDetails((com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsRequest) request,
              (io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsResponse>) responseObserver);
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
          getUpdateLocationDetailsMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsRequest,
              com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.LocationDetailsResponse>(
                service, METHODID_UPDATE_LOCATION_DETAILS)))
        .build();
  }

  private static abstract class LocationDetailsServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    LocationDetailsServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.finnomo.mw.grpc.config.LocationDetailsServiceOuterClass.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("LocationDetailsService");
    }
  }

  private static final class LocationDetailsServiceFileDescriptorSupplier
      extends LocationDetailsServiceBaseDescriptorSupplier {
    LocationDetailsServiceFileDescriptorSupplier() {}
  }

  private static final class LocationDetailsServiceMethodDescriptorSupplier
      extends LocationDetailsServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    LocationDetailsServiceMethodDescriptorSupplier(String methodName) {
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
      synchronized (LocationDetailsServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new LocationDetailsServiceFileDescriptorSupplier())
              .addMethod(getUpdateLocationDetailsMethod())
              .build();
        }
      }
    }
    return result;
  }
}
