package com.jobportal.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.Point;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobportal.dao.ProposalDAO;
import com.jobportal.dto.ProposalDTO;
import com.jobportal.model.Proposal;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ProposalService {
	
	@Autowired
	ProposalDAO dao;
	
	@Autowired
	ModelMapper modelMapper;
	
	@Autowired
	ModelMapperService modelMapperService;
	
	@Autowired
	LocationService locationService;
	
	
	public List<ProposalDTO> findAll()
	{
		log.debug(">>> Entering findAll()");
		log.info("findAll(): find query executing");
		log.debug("<<< Exiting findAll()");
		return dao.findAll().stream().map(proposal -> 
			modelMapper.map(proposal, ProposalDTO.class)).collect(Collectors.toList());
	}
	
	public ProposalDTO findById(String id)
	{
		log.debug(">>> Entering findById(id={})", id);
		long start = System.currentTimeMillis();
		Optional<Proposal> optProposal = dao.findById(id);
		
		if (!optProposal.isPresent()) {
			log.info("findById(id)={}: find query executed in {} ms", id, (System.currentTimeMillis() - start));
			log.debug("findById(id={}): optProposal → {}", id, optProposal);
			return null;
		}

		log.debug("<<< Exiting findById(id={})", id);
		return modelMapper.map(optProposal.get(), ProposalDTO.class);
	}
	
	public List<ProposalDTO> findByJobId(String jobId)
	{
		log.debug(">>> Entering findByJobId(jobId={})", jobId);
		log.info("findByJobId(jobId)={}: find query executing", jobId);
		log.debug("<<< Exiting findByJobId(jobId={})", jobId);
		return dao.findByJobId(jobId).stream().map(proposal -> 
			modelMapper.map(proposal, ProposalDTO.class)).collect(Collectors.toList());
	}
	
	@Transactional
	public String createProposal(ProposalDTO proposalDTO)
	{
		log.debug(">>> Entering createProposal(proposalDTO={})", proposalDTO);
		Proposal proposal = modelMapper.map(proposalDTO, Proposal.class);
		proposal.setCreatedOn((new Date()).toString());
		log.debug("createProposal(proposalDTO={}): proposal → {}", proposalDTO, proposal);
		long start = System.currentTimeMillis();
		proposal.setUpdatedOn(proposal.getCreatedOn());
		log.debug("createProposal(proposalDTO={}): proposal → {}", (proposalDTO == null ? "null" : "[proposalId=" + proposalDTO.getProposalId() + ", jobId=" + proposalDTO.getJobId() + ", coverLetter=" + proposalDTO.getCoverLetter() + ", bidPrice=" + proposalDTO.getBidPrice() + ", estimatedTime=" + proposalDTO.getEstimatedTime() + ", lat=" + proposalDTO.getLat() + ", lng=" + proposalDTO.getLng() + ", status=" + proposalDTO.getStatus() + "]"), (proposal == null ? "null" : "[proposalId=" + proposal.getProposalId() + ", jobId=" + proposal.getJobId() + ", coverLetter=" + proposal.getCoverLetter() + ", bidPrice=" + proposal.getBidPrice() + ", estimatedTime=" + proposal.getEstimatedTime() + ", status=" + proposal.getStatus() + "]"));
		
		Point point = new Point(proposalDTO.getLng(), proposalDTO.getLat());
		log.debug("createProposal(proposalDTO={}): point → {}", proposalDTO, point);
		log.info("createProposal(proposalDTO)={}: save query executed in {} ms", proposalDTO, (System.currentTimeMillis() - start));
		proposal.setPoint(point);
		
		dao.save(proposal);
		
		//locationService.findByAddress(job.getProposalId(), jobDTO.getCompleteAddress());
		
		log.debug("<<< Exiting createProposal(proposalDTO={})", proposalDTO);
		return proposal.getProposalId();
	}
	
	
	@Transactional
	public void updateProposal(ProposalDTO proposalDTO)
	{
		log.debug(">>> Entering updateProposal(proposalDTO={})", proposalDTO);
		long start = System.currentTimeMillis();
		Optional<Proposal> optProposal = dao.findById(proposalDTO.getProposalId());
		
		if (!optProposal.isPresent()) {
			log.debug("updateProposal(proposalDTO={}): optProposal → {}", proposalDTO, optProposal);
			log.info("updateProposal(proposalDTO)={}: find query executed in {} ms", proposalDTO, (System.currentTimeMillis() - start));
			return;
		}

		Proposal proposal = optProposal.get();
		proposal.setUpdatedOn((new Date()).toString());
		log.debug("updateProposal(proposalDTO={}): proposal → {}", proposalDTO, proposal);
		
		Point point = new Point(proposalDTO.getLng(), proposalDTO.getLat());
		proposal.setPoint(point);
		log.debug("updateProposal(proposalDTO={}): proposal → {}", (proposalDTO == null ? "null" : "[proposalId=" + proposalDTO.getProposalId() + ", jobId=" + proposalDTO.getJobId() + ", coverLetter=" + proposalDTO.getCoverLetter() + ", bidPrice=" + proposalDTO.getBidPrice() + ", estimatedTime=" + proposalDTO.getEstimatedTime() + ", lat=" + proposalDTO.getLat() + ", lng=" + proposalDTO.getLng() + ", status=" + proposalDTO.getStatus() + "]"), (proposal == null ? "null" : "[proposalId=" + proposal.getProposalId() + ", jobId=" + proposal.getJobId() + ", coverLetter=" + proposal.getCoverLetter() + ", bidPrice=" + proposal.getBidPrice() + ", estimatedTime=" + proposal.getEstimatedTime() + ", status=" + proposal.getStatus() + "]"));
		log.debug("updateProposal(proposalDTO={}): point → {}", proposalDTO, point);
		
		modelMapperService.getNonNullModelMapper().map(proposalDTO, proposal);
		
		dao.save(proposal);
		log.info("updateProposal(proposalDTO)={}: save query executed in {} ms", proposalDTO, (System.currentTimeMillis() - start));
		log.debug("<<< Exiting updateProposal(proposalDTO={})", proposalDTO);
	}

	// --- Error simulation: IndexOutOfBoundsException ---
	public String selectProposalAt(int index)
	{
		log.debug(">>> Entering selectProposalAt(index={})", index);
		try {
			List<String> shortlist = java.util.Arrays.asList("proposal-1", "proposal-2", "proposal-3");
			String chosen = shortlist.get(index);
			return "selected=" + chosen;
		} catch (Exception e) {
			log.error("selectProposalAt(index={}): proposal index out of range while selecting shortlisted proposal - {}", index, e.getMessage(), e);
			String result = "selectProposalAt failed: " + e.getMessage();
			log.info("<<< Exiting selectProposalAt(index={}) -> {}", index, result);
			return result;
		}
	}
}
