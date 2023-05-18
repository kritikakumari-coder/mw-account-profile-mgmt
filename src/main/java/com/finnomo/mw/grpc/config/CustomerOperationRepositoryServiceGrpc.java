package com.finnomo.mw.grpc.config;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.54.1)",
    comments = "Source: CustomerOperationRepository.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class CustomerOperationRepositoryServiceGrpc {

  private CustomerOperationRepositoryServiceGrpc() {}

  public static final String SERVICE_NAME = "com.finnomo.mw.grpc.config.CustomerOperationRepositoryService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationRequest,
      com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationResponse> getSaveAndFlushMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "saveAndFlush",
      requestType = com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationRequest.class,
      responseType = com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationRequest,
      com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationResponse> getSaveAndFlushMethod() {
    io.grpc.MethodDescriptor<com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationRequest, com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationResponse> getSaveAndFlushMethod;
    if ((getSaveAndFlushMethod = CustomerOperationRepositoryServiceGrpc.getSaveAndFlushMethod) == null) {
      synchronized (CustomerOperationRepositoryServiceGrpc.class) {
        if ((getSaveAndFlushMethod = CustomerOperationRepositoryServiceGrpc.getSaveAndFlushMethod) == null) {
          CustomerOperationRepositoryServiceGrpc.getSaveAndFlushMethod = getSaveAndFlushMethod =
              io.grpc.MethodDescriptor.<com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationRequest, com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "saveAndFlush"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationResponse.getDefaultInstance()))
              .setSchemaDescriptor(new CustomerOperationRepositoryServiceMethodDescriptorSupplier("saveAndFlush"))
              .build();
        }
      }
    }
    return getSaveAndFlushMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static CustomerOperationRepositoryServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<CustomerOperationRepositoryServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<CustomerOperationRepositoryServiceStub>() {
        @java.lang.Override
        public CustomerOperationRepositoryServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new CustomerOperationRepositoryServiceStub(channel, callOptions);
        }
      };
    return CustomerOperationRepositoryServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static CustomerOperationRepositoryServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<CustomerOperationRepositoryServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<CustomerOperationRepositoryServiceBlockingStub>() {
        @java.lang.Override
        public CustomerOperationRepositoryServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new CustomerOperationRepositoryServiceBlockingStub(channel, callOptions);
        }
      };
    return CustomerOperationRepositoryServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static CustomerOperationRepositoryServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<CustomerOperationRepositoryServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<CustomerOperationRepositoryServiceFutureStub>() {
        @java.lang.Override
        public CustomerOperationRepositoryServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new CustomerOperationRepositoryServiceFutureStub(channel, callOptions);
        }
      };
    return CustomerOperationRepositoryServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void saveAndFlush(com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSaveAndFlushMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service CustomerOperationRepositoryService.
   */
  public static abstract class CustomerOperationRepositoryServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return CustomerOperationRepositoryServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service CustomerOperationRepositoryService.
   */
  public static final class CustomerOperationRepositoryServiceStub
      extends io.grpc.stub.AbstractAsyncStub<CustomerOperationRepositoryServiceStub> {
    private CustomerOperationRepositoryServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected CustomerOperationRepositoryServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new CustomerOperationRepositoryServiceStub(channel, callOptions);
    }

    /**
     */
    public void saveAndFlush(com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationRequest request,
        io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSaveAndFlushMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service CustomerOperationRepositoryService.
   */
  public static final class CustomerOperationRepositoryServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<CustomerOperationRepositoryServiceBlockingStub> {
    private CustomerOperationRepositoryServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected CustomerOperationRepositoryServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new CustomerOperationRepositoryServiceBlockingStub(channel, callOptions);
    }

    /**
     */
    public com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationResponse saveAndFlush(com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSaveAndFlushMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service CustomerOperationRepositoryService.
   */
  public static final class CustomerOperationRepositoryServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<CustomerOperationRepositoryServiceFutureStub> {
    private CustomerOperationRepositoryServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected CustomerOperationRepositoryServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new CustomerOperationRepositoryServiceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationResponse> saveAndFlush(
        com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSaveAndFlushMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_SAVE_AND_FLUSH = 0;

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
        case METHODID_SAVE_AND_FLUSH:
          serviceImpl.saveAndFlush((com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationRequest) request,
              (io.grpc.stub.StreamObserver<com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationResponse>) responseObserver);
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
          getSaveAndFlushMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationRequest,
              com.finnomo.mw.grpc.config.CustomerOperationRepository.CustomerOperationResponse>(
                service, METHODID_SAVE_AND_FLUSH)))
        .build();
  }

  private static abstract class CustomerOperationRepositoryServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    CustomerOperationRepositoryServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.finnomo.mw.grpc.config.CustomerOperationRepository.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("CustomerOperationRepositoryService");
    }
  }

  private static final class CustomerOperationRepositoryServiceFileDescriptorSupplier
      extends CustomerOperationRepositoryServiceBaseDescriptorSupplier {
    CustomerOperationRepositoryServiceFileDescriptorSupplier() {}
  }

  private static final class CustomerOperationRepositoryServiceMethodDescriptorSupplier
      extends CustomerOperationRepositoryServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    CustomerOperationRepositoryServiceMethodDescriptorSupplier(String methodName) {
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
      synchronized (CustomerOperationRepositoryServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new CustomerOperationRepositoryServiceFileDescriptorSupplier())
              .addMethod(getSaveAndFlushMethod())
              .build();
        }
      }
    }
    return result;
  }
}
