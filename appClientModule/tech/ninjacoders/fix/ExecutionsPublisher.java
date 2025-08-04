package tech.ninjacoders.fix;

import quickfix.fix44.ExecutionReport;
import quickfix.fix44.OrderCancelReject;

public interface ExecutionsPublisher {

	public void registerSubscriber(ExecutionsSubscriber s);
	public void removeSubscriber(ExecutionsSubscriber s);
	public void notifySubscribers(ExecutionReport executionReport);
	public void notifySubscribers(OrderCancelReject cancelReject);
}
