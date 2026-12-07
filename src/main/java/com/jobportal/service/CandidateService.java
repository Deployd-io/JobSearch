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

import com.jobportal.dao.CandidateDAO;
import com.jobportal.dto.CandidateDTO;
import com.jobportal.model.Candidate;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CandidateService {

	@Autowired
	CandidateDAO dao;
	
	@Autowired
	ModelMapper modelMapper;
	
	@Autowired
	ModelMapperService modelMapperService;
	
	
	public List<CandidateDTO> findAll()
	{
		log.debug(">>> Entering findAll()");
		log.info("findAll(): find query executing");
		log.debug("<<< Exiting findAll()");
		return dao.findAll().stream().map(cndt -> 
			modelMapper.map(cndt, CandidateDTO.class)).collect(Collectors.toList());
	}
	
	public CandidateDTO findById(String id)
	{
		log.debug(">>> Entering findById(id={})", id);
		long start = System.currentTimeMillis();
		Optional<Candidate> optCndt = dao.findById(id);
		
		if (!optCndt.isPresent()) {
			log.info("findById(id)={}: find query executed in {} ms", id, (System.currentTimeMillis() - start));
			log.debug("findById(id={}): optCndt → {}", id, optCndt);
			return null;
		}

		log.debug("<<< Exiting findById(id={})", id);
		return modelMapper.map(optCndt.get(), CandidateDTO.class);
	}
	
	@Transactional
	public String createCandidate(CandidateDTO cndtDTO)
	{
		log.debug(">>> Entering createCandidate(cndtDTO={})", cndtDTO);
		Candidate cndt = modelMapper.map(cndtDTO, Candidate.class);
		cndt.setCreatedOn((new Date()).toString());
		log.debug("createCandidate(cndtDTO={}): cndt → {}", cndtDTO, cndt);
		long start = System.currentTimeMillis();
		cndt.setUpdatedOn(cndt.getCreatedOn());
		log.debug("createCandidate(cndtDTO={}): cndt → {}", (cndtDTO == null ? "null" : "[candidateId=" + cndtDTO.getCandidateId() + ", name=" + cndtDTO.getName() + ", skills=" + cndtDTO.getSkills() + ", desiredJobType=" + cndtDTO.getDesiredJobType() + ", resume=" + cndtDTO.getResume() + ", coverLetter=" + cndtDTO.getCoverLetter() + ", linkedInProfile=" + cndtDTO.getLinkedInProfile() + ", personalIntro=" + cndtDTO.getPersonalIntro() + ", additionalInfo=" + cndtDTO.getAdditionalInfo() + ", lat=" + cndtDTO.getLat() + ", lng=" + cndtDTO.getLng() + "]"), (cndt == null ? "null" : "[candidateId=" + cndt.getCandidateId() + ", name=" + cndt.getName() + ", skills=" + cndt.getSkills() + ", desiredJobType=" + cndt.getDesiredJobType() + ", resume=" + cndt.getResume() + ", coverLetter=" + cndt.getCoverLetter() + ", linkedInProfile=" + cndt.getLinkedInProfile() + ", personalIntro=" + cndt.getPersonalIntro() + ", additionalInfo=" + cndt.getAdditionalInfo() + "]"));
		
		Point point = new Point(cndtDTO.getLng(), cndtDTO.getLat());
		log.debug("createCandidate(cndtDTO={}): point → {}", cndtDTO, point);
		log.info("createCandidate(cndtDTO)={}: save query executed in {} ms", cndtDTO, (System.currentTimeMillis() - start));
		cndt.setPoint(point);
		
		dao.save(cndt);
		
		log.debug("<<< Exiting createCandidate(cndtDTO={})", cndtDTO);
		return cndt.getCandidateId();
	}
	
	
	@Transactional
	public void updateCandidate(CandidateDTO cndtDTO)
	{
		log.debug(">>> Entering updateCandidate(cndtDTO={})", cndtDTO);
		long start = System.currentTimeMillis();
		Optional<Candidate> optCndt = dao.findById(cndtDTO.getCandidateId());
		
		if (!optCndt.isPresent()) {
			log.debug("updateCandidate(cndtDTO={}): optCndt → {}", cndtDTO, optCndt);
			log.info("updateCandidate(cndtDTO)={}: find query executed in {} ms", cndtDTO, (System.currentTimeMillis() - start));
			return;
		}

		Candidate cndt = optCndt.get();
		cndt.setUpdatedOn((new Date()).toString());
		log.debug("updateCandidate(cndtDTO={}): cndt → {}", cndtDTO, cndt);
		
		Point point = new Point(cndtDTO.getLng(), cndtDTO.getLat());
		cndt.setPoint(point);
		log.debug("updateCandidate(cndtDTO={}): cndt → {}", (cndtDTO == null ? "null" : "[candidateId=" + cndtDTO.getCandidateId() + ", name=" + cndtDTO.getName() + ", skills=" + cndtDTO.getSkills() + ", desiredJobType=" + cndtDTO.getDesiredJobType() + ", resume=" + cndtDTO.getResume() + ", coverLetter=" + cndtDTO.getCoverLetter() + ", linkedInProfile=" + cndtDTO.getLinkedInProfile() + ", personalIntro=" + cndtDTO.getPersonalIntro() + ", additionalInfo=" + cndtDTO.getAdditionalInfo() + ", lat=" + cndtDTO.getLat() + ", lng=" + cndtDTO.getLng() + "]"), (cndt == null ? "null" : "[candidateId=" + cndt.getCandidateId() + ", name=" + cndt.getName() + ", skills=" + cndt.getSkills() + ", desiredJobType=" + cndt.getDesiredJobType() + ", resume=" + cndt.getResume() + ", coverLetter=" + cndt.getCoverLetter() + ", linkedInProfile=" + cndt.getLinkedInProfile() + ", personalIntro=" + cndt.getPersonalIntro() + ", additionalInfo=" + cndt.getAdditionalInfo() + "]"));
		log.debug("updateCandidate(cndtDTO={}): point → {}", cndtDTO, point);
		
		modelMapperService.getNonNullModelMapper().map(cndtDTO, cndt);
		
		dao.save(cndt);
		log.info("updateCandidate(cndtDTO)={}: save query executed in {} ms", cndtDTO, (System.currentTimeMillis() - start));
		log.debug("<<< Exiting updateCandidate(cndtDTO={})", cndtDTO);
	}

	// --- Error simulation: ArithmeticException (divide by zero) ---
	public String scoreCandidateMatch(int totalApplicants)
	{
		log.debug(">>> Entering scoreCandidateMatch(totalApplicants={})", totalApplicants);
		try {
			int matched = 5;
			int percentage = (matched * 100) / totalApplicants;
			return "match=" + percentage + "%";
		} catch (Exception e) {
			log.error("scoreCandidateMatch(totalApplicants={}): arithmetic error computing candidate match percentage - {}", totalApplicants, e.getMessage(), e);
			String result = "scoreCandidateMatch failed: " + e.getMessage();
			log.info("<<< Exiting scoreCandidateMatch(totalApplicants={}) -> {}", totalApplicants, result);
			return result;
		}
	}

}
