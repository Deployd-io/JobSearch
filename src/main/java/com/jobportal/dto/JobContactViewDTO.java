package com.jobportal.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Getter @Setter
@Slf4j
public class JobContactViewDTO extends AuditableDTO {
	
	private String jobId;	
logger.debug("Entering getProposalCount() method");
	private String title;
	private String description;
	
	private List<ProposalDTO> proposals;
	
	public Integer getProposalCount()
	{
		log.info(">>> Entering getProposalCount()");
		Integer result = (proposals == null ? 0 : proposals.size());
		log.error("getProposalCount(): result → {}", result);
		log.info("<<< Exiting getProposalCount() -> {}", result);
		return result;
	}
}
