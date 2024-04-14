package com.finnomo.mw.grpc.config;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.54.1)",
    comments = "Source: JourneyCustomerIdMappingRepository.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class JourneyCustomerIdMappingRepositoryServiceGrpc {

  private JourneyCustomerIdMappingRepositoryServiceGrpc() {}

  public static final String SERVICE_NAME = "com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepositoryService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingRequest,
      com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingResponse> getFindByJourneyCodeMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "findByJourneyCode",
      requestType = com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingRequest.class,
      responseType = com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingRequest,
      com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingResponse> getFindByJourneyCodeMethod() {
    io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingRequest, com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingResponse> getFindByJourneyCodeMethod;
    if ((getFindByJourneyCodeMethod = JourneyCustomerIdMappingRepositoryServiceGrpc.getFindByJourneyCodeMethod) == null) {
      synchronized (JourneyCustomerIdMappingRepositoryServiceGrpc.class) {
        if ((getFindByJourneyCodeMethod = JourneyCustomerIdMappingRepositoryServiceGrpc.getFindByJourneyCodeMethod) == null) {
          JourneyCustomerIdMappingRepositoryServiceGrpc.getFindByJourneyCodeMethod = getFindByJourneyCodeMethod =
              io.grpc.MethodDescriptor.<com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingRequest, com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "findByJourneyCode"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingResponse.getDefaultInstance()))
              .setSchemaDescriptor(new JourneyCustomerIdMappingRepositoryServiceMethodDescriptorSupplier("findByJourneyCode"))
              .build();
        }
      }
    }
    return getFindByJourneyCodeMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static JourneyCustomerIdMappingRepositoryServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<JourneyCustomerIdMappingRepositoryServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<JourneyCustomerIdMappingRepositoryServiceStub>() {
        @java.lang.Override
        public JourneyCustomerIdMappingRepositoryServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new JourneyCustomerIdMappingRepositoryServiceStub(channel, callOptions);
        }
      };
    return JourneyCustomerIdMappingRepositoryServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static JourneyCustomerIdMappingRepositoryServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<JourneyCustomerIdMappingRepositoryServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<JourneyCustomerIdMappingRepositoryServiceBlockingStub>() {
        @java.lang.Override
        public JourneyCustomerIdMappingRepositoryServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new JourneyCustomerIdMappingRepositoryServiceBlockingStub(channel, callOptions);
        }
      };
    return JourneyCustomerIdMappingRepositoryServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static JourneyCustomerIdMappingRepositoryServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<JourneyCustomerIdMappingRepositoryServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<JourneyCustomerIdMappingRepositoryServiceFutureStub>() {
        @java.lang.Override
        public JourneyCustomerIdMappingRepositoryServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new JourneyCustomerIdMappingRepositoryServiceFutureStub(channel, callOptions);
        }
      };
    return JourneyCustomerIdMappingRepositoryServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void findByJourneyCode(com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getFindByJourneyCodeMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service JourneyCustomerIdMappingRepositoryService.
   */
  public static abstract class JourneyCustomerIdMappingRepositoryServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return JourneyCustomerIdMappingRepositoryServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service JourneyCustomerIdMappingRepositoryService.
   */
  public static final class JourneyCustomerIdMappingRepositoryServiceStub
      extends io.grpc.stub.AbstractAsyncStub<JourneyCustomerIdMappingRepositoryServiceStub> {
    private JourneyCustomerIdMappingRepositoryServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected JourneyCustomerIdMappingRepositoryServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new JourneyCustomerIdMappingRepositoryServiceStub(channel, callOptions);
    }

    /**
     */
    public void findByJourneyCode(com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getFindByJourneyCodeMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service JourneyCustomerIdMappingRepositoryService.
   */
  public static final class JourneyCustomerIdMappingRepositoryServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<JourneyCustomerIdMappingRepositoryServiceBlockingStub> {
    private JourneyCustomerIdMappingRepositoryServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected JourneyCustomerIdMappingRepositoryServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new JourneyCustomerIdMappingRepositoryServiceBlockingStub(channel, callOptions);
    }

    /**
     */
    public com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingResponse findByJourneyCode(com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getFindByJourneyCodeMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service JourneyCustomerIdMappingRepositoryService.
   */
  public static final class JourneyCustomerIdMappingRepositoryServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<JourneyCustomerIdMappingRepositoryServiceFutureStub> {
    private JourneyCustomerIdMappingRepositoryServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected JourneyCustomerIdMappingRepositoryServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new JourneyCustomerIdMappingRepositoryServiceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingResponse> findByJourneyCode(
        com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getFindByJourneyCodeMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_FIND_BY_JOURNEY_CODE = 0;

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
        case METHODID_FIND_BY_JOURNEY_CODE:
          serviceImpl.findByJourneyCode((com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingRequest) request,
              (io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingResponse>) responseObserver);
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
          getFindByJourneyCodeMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingRequest,
              com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.JourneyCustomerIdMappingResponse>(
                service, METHODID_FIND_BY_JOURNEY_CODE)))
        .build();
  }

  private static abstract class JourneyCustomerIdMappingRepositoryServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    JourneyCustomerIdMappingRepositoryServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.finnomo.mw.grpc.config.JourneyCustomerIdMappingRepository.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("JourneyCustomerIdMappingRepositoryService");
    }
  }

  private static final class JourneyCustomerIdMappingRepositoryServiceFileDescriptorSupplier
      extends JourneyCustomerIdMappingRepositoryServiceBaseDescriptorSupplier {
    JourneyCustomerIdMappingRepositoryServiceFileDescriptorSupplier() {}
  }

  private static final class JourneyCustomerIdMappingRepositoryServiceMethodDescriptorSupplier
      extends JourneyCustomerIdMappingRepositoryServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    JourneyCustomerIdMappingRepositoryServiceMethodDescriptorSupplier(String methodName) {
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
      synchronized (JourneyCustomerIdMappingRepositoryServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new JourneyCustomerIdMappingRepositoryServiceFileDescriptorSupplier())
              .addMethod(getFindByJourneyCodeMethod())
              .build();
        }
      }
    }
    return result;
  }
}
