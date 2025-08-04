package tech.ninjacoders.fix;


import java.util.Properties;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import javax.jms.Connection;
import javax.jms.ConnectionFactory;
import javax.jms.JMSException;
import javax.jms.MessageProducer;
import javax.jms.ObjectMessage;
import javax.jms.Session;
import javax.jms.Topic;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;

import quickfix.fix44.ExecutionReport;
import quickfix.fix44.OrderCancelReject;





public class TradesSubscriber implements ExecutionsSubscriber { 
	
	private BlockingQueue<ExecutionReport> execReportQueue = new LinkedBlockingQueue<ExecutionReport>();
	
	private MessageProducer messageProducer;
	private Session jmsSession;
	private Connection connection;
	private Topic topicProton;
	

	
	
	private Context createInitialContext() throws NamingException {
		
		
		Properties jndiProperties = new Properties();
		jndiProperties.put(Context.INITIAL_CONTEXT_FACTORY, "org.wildfly.naming.client.WildFlyInitialContextFactory"); 
		jndiProperties.put(Context.PROVIDER_URL, "http-remoting://10.242.4.201:8080"); 
		jndiProperties.put(Context.SECURITY_PRINCIPAL, "ashtar");
		jndiProperties.put(Context.SECURITY_CREDENTIALS, "bovespa123$");
		return new InitialContext(jndiProperties);
	}
	
	
	public TradesSubscriber() throws NamingException, JMSException {
		
		 Context ctx = createInitialContext();
		 ConnectionFactory factory = (ConnectionFactory) ctx.lookup("/jms/RemoteConnectionFactory");
		 topicProton = (Topic) ctx.lookup("java:/jms/topic/ExecReportTopic");
		 connection = (Connection) factory.createConnection("ashtar", "bovespa123$");
		 connection.start(); // importante!
		 init();


	 
		 

	}
	
	
	 private void init() {
	        try {
	        	
	        	jmsSession = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
	        	messageProducer = jmsSession.createProducer(topicProton);
	        	
	        } catch (JMSException e) {
	            e.printStackTrace(); // loga de forma mais estruturada em prod
	        }
	    }
	
	
	
	public void close() {
        try {
            if (messageProducer != null) messageProducer.close();
            if (jmsSession != null) jmsSession.close();
        } catch (JMSException ignored) {}
    }


	
	 public void startConsumer() {
	        new Thread(() -> {
	            try {
	                while (true) {
	                	
	                    processQueue(execReportQueue.take());
	                    
	                }
	            } catch (Exception e) {
	                Thread.currentThread().interrupt();
	            }
	        }).start();
	    }
	 
	 



	@Override
	public  void updateExecution(ExecutionReport executionReport) {


		try {
			execReportQueue.put(executionReport);
		} catch (Exception e) {
		
			e.printStackTrace();
		}
		
	}
	
	
	public synchronized void send(ExecutionReport executionReport) {
	    try {
	        ObjectMessage message = jmsSession.createObjectMessage(executionReport);
	        messageProducer.send(message);
	    } catch (JMSException e) {
	        System.err.println("Erro no envio: " + e.getMessage());
	        resetConnection(); // reconecta tudo
	        try {
	            ObjectMessage message = jmsSession.createObjectMessage(executionReport);
	            messageProducer.send(message);
	        } catch (JMSException ex) {
	            ex.printStackTrace();
	        }
	    }
	}
	
	
//	public  void send(ExecutionReport executionReport) {
//        try {
//        	
//            ObjectMessage message = jmsSession.createObjectMessage(executionReport);
//            messageProducer.send(message);
//            
//        } catch (JMSException e) {
//            System.err.println("Erro no envio, tentando recriar session/producer: " + e.getMessage());
//            try {
//                close();
//                init(); // recria
//                ObjectMessage message = jmsSession.createObjectMessage(executionReport);
//                messageProducer.send(message);
//            } catch (JMSException ex) {
//                ex.printStackTrace();
//            }
//        }
//    }
	
	
	private void resetConnection() {
	    try {
	        System.err.println("Reconectando JMS...");
	        close(); // fecha session e producer
	        if (connection != null) {
	            connection.close(); // fecha a connection antiga (mesmo morta)
	        }
	        // recria tudo
	        Context ctx = createInitialContext();
	        ConnectionFactory factory = (ConnectionFactory) ctx.lookup("/jms/RemoteConnectionFactory");
	        topicProton = (Topic) ctx.lookup("java:/jms/topic/ExecReportTopic");
	        connection = factory.createConnection("ashtar", "bovespa123$");
	        connection.start(); // importante!
	        init(); // recria session e producer
	    } catch (Exception ex) {
	        ex.printStackTrace();
	    }
	}


	
	
	
	


	public synchronized void processQueue(ExecutionReport executionReport) {
		
		
		

	
		try {
			
	
			


			switch (executionReport.getOrdStatus().getValue()) {
			
			case '0':
		
				send(executionReport);
				
			
				
				break;
				
			case '1':



				send(executionReport);

				break;

			case '2':

					

				send(executionReport);

				break;

			case '4':

				
				send(executionReport);
						
				break;

			case '5':
				
				send(executionReport);
				break;

			}

		

		} catch (Exception e) {
			
			e.printStackTrace();
		}

	}

	@Override
	public void updateReject(OrderCancelReject cancelReject) {

	}

}
