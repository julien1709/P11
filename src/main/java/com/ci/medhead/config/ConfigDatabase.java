package com.ci.medhead.config;

import javax.sql.DataSource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

@Configuration
public class ConfigDatabase {

	@Bean(name = "dataSource")
	public DataSource buildDataSource() {
		DriverManagerDataSource dataSource = new DriverManagerDataSource();
		dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
		String jdbc = System.getenv("JDBC_URL");
		dataSource.setUrl(jdbc);
		dataSource.setUsername(System.getenv("MYSQL_USERNAME"));
		dataSource.setPassword(System.getenv("MYSQL_PASSWORD"));
		return dataSource;
	}
}
