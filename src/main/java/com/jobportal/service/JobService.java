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

import com.jobportal.dao.JobDAO;
import com.jobportal.dto.JobContactViewDTO;
import com.jobportal.dto.JobDTO;
import com.jobportal.dto.LocationDTO;
import com.jobportal.model.Job;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class JobService {
	
	@Autowired
	JobDAO dao;
	
	@Autowired
	ModelMapper modelMapper;
	
	@Autowired
	ModelMapperService modelMapperService;

	@Autowired
	ProposalService proposalService;
	
	
	public List<JobDTO> findAll()
	{
		log.debug(">>> Entering findAll()");
		log.info("findAll(): find query executing");
		log.debug("<<< Exiting findAll()");
		return dao.findAll().stream().map(job -> 
			modelMapper.map(job, JobDTO.class)).collect(Collectors.toList());
	}
	
	public JobDTO findById(String id)
	{
		log.debug(">>> Entering findById(id={})", id);
		long start = System.currentTimeMillis();
		Optional<Job> optJob = dao.findById(id);
		
		if (!optJob.isPresent()) {
			log.info("findById(id)={}: find query executed in {} ms", id, (System.currentTimeMillis() - start));
			log.debug("findById(id={}): optJob → {}", id, optJob);
			return null;
		}

		log.debug("<<< Exiting findById(id={})", id);
		return modelMapper.map(optJob.get(), JobDTO.class);
	}
	
	public List<JobContactViewDTO> findByContactEmail(String contactEmail)
	{
		log.debug(">>> Entering findByContactEmail(contactEmail={})", contactEmail);
		long start = System.currentTimeMillis();
		List jobs1 = dao.findByContactEmail(contactEmail);
		
		List<JobContactViewDTO> jobs = dao.findByContactEmail(contactEmail).stream().map(job -> 
			modelMapper.map(job, JobContactViewDTO.class)).collect(Collectors.toList());
			log.info("findByContactEmail(contactEmail)={}: find query executed in {} ms", contactEmail, (System.currentTimeMillis() - start));
			log.debug("findByContactEmail(contactEmail={}): jobs1 → {}", contactEmail, jobs1);
		
		// fill in the proposal details
		jobs.forEach(job -> {
			job.setProposals(proposalService.findByJobId(job.getJobId()));
			log.debug("findByContactEmail(contactEmail={}): job → {}", contactEmail, job);
		});
		
		log.debug("<<< Exiting findByContactEmail(contactEmail={})", contactEmail);
		return jobs;
	}
	
	@Transactional
	public String createJob(JobDTO jobDTO)
	{
		log.debug(">>> Entering createJob(jobDTO={})", jobDTO);
		Job job = modelMapper.map(jobDTO, Job.class);
		job.setCreatedOn((new Date()).toString());
		log.debug("createJob(jobDTO={}): job → {}", jobDTO, job);
		long start = System.currentTimeMillis();
		job.setUpdatedOn(job.getCreatedOn());
		log.debug("createJob(jobDTO={}): job → {}", (jobDTO == null ? "null" : "[jobId=" + jobDTO.getJobId() + ", title=" + jobDTO.getTitle() + ", description=" + jobDTO.getDescription() + ", startDate=" + jobDTO.getStartDate() + ", companyName=" + jobDTO.getCompanyName() + ", additionalInfo=" + jobDTO.getAdditionalInfo() + ", categoryId=" + jobDTO.getCategoryId() + ", city=" + jobDTO.getCity() + ", state=" + jobDTO.getState() + ", country=" + jobDTO.getCountry() + ", lat=" + jobDTO.getLat() + ", lng=" + jobDTO.getLng() + ", skills=" + jobDTO.getSkills() + ", yearsOfExpNeeded=" + jobDTO.getYearsOfExpNeeded() + ", salaryType=" + jobDTO.getSalaryType() + ", salary=" + jobDTO.getSalary() + ", salaryCurrency=" + jobDTO.getSalaryCurrency() + "]"), (job == null ? "null" : "[jobId=" + job.getJobId() + ", title=" + job.getTitle() + ", description=" + job.getDescription() + ", startDate=" + job.getStartDate() + ", companyName=" + job.getCompanyName() + ", additionalInfo=" + job.getAdditionalInfo() + ", categoryId=" + job.getCategoryId() + ", city=" + job.getCity() + ", state=" + job.getState() + ", country=" + job.getCountry() + ", skills=" + job.getSkills() + ", yearsOfExpNeeded=" + job.getYearsOfExpNeeded() + ", salaryType=" + job.getSalaryType() + ", salary=" + job.getSalary() + ", salaryCurrency=" + job.getSalaryCurrency() + "]"));
		
		Point point = new Point(jobDTO.getLng(), jobDTO.getLat());
		log.debug("createJob(jobDTO={}): point → {}", jobDTO, point);
		log.info("createJob(jobDTO)={}: save query executed in {} ms", jobDTO, (System.currentTimeMillis() - start));
		job.setPoint(point);
		
		dao.save(job);
		
		//locationService.findByAddress(job.getJobId(), jobDTO.getCompleteAddress());
		
		log.debug("<<< Exiting createJob(jobDTO={})", jobDTO);
		return job.getJobId();
	}
	
	
	@Transactional
	public void updateJob(JobDTO jobDTO)
	{
		log.debug(">>> Entering updateJob(jobDTO={})", jobDTO);
		long start = System.currentTimeMillis();
		Optional<Job> optJob = dao.findById(jobDTO.getJobId());
		
		if (!optJob.isPresent()) {
			log.debug("updateJob(jobDTO={}): optJob → {}", jobDTO, optJob);
			log.info("updateJob(jobDTO)={}: find query executed in {} ms", jobDTO, (System.currentTimeMillis() - start));
			return;
		}

		Job job = optJob.get();
		job.setUpdatedOn((new Date()).toString());
		log.debug("updateJob(jobDTO={}): job → {}", jobDTO, job);
		
		Point point = new Point(jobDTO.getLng(), jobDTO.getLat());
		job.setPoint(point);
		log.debug("updateJob(jobDTO={}): job → {}", (jobDTO == null ? "null" : "[jobId=" + jobDTO.getJobId() + ", title=" + jobDTO.getTitle() + ", description=" + jobDTO.getDescription() + ", startDate=" + jobDTO.getStartDate() + ", companyName=" + jobDTO.getCompanyName() + ", additionalInfo=" + jobDTO.getAdditionalInfo() + ", categoryId=" + jobDTO.getCategoryId() + ", city=" + jobDTO.getCity() + ", state=" + jobDTO.getState() + ", country=" + jobDTO.getCountry() + ", lat=" + jobDTO.getLat() + ", lng=" + jobDTO.getLng() + ", skills=" + jobDTO.getSkills() + ", yearsOfExpNeeded=" + jobDTO.getYearsOfExpNeeded() + ", salaryType=" + jobDTO.getSalaryType() + ", salary=" + jobDTO.getSalary() + ", salaryCurrency=" + jobDTO.getSalaryCurrency() + "]"), (job == null ? "null" : "[jobId=" + job.getJobId() + ", title=" + job.getTitle() + ", description=" + job.getDescription() + ", startDate=" + job.getStartDate() + ", companyName=" + job.getCompanyName() + ", additionalInfo=" + job.getAdditionalInfo() + ", categoryId=" + job.getCategoryId() + ", city=" + job.getCity() + ", state=" + job.getState() + ", country=" + job.getCountry() + ", skills=" + job.getSkills() + ", yearsOfExpNeeded=" + job.getYearsOfExpNeeded() + ", salaryType=" + job.getSalaryType() + ", salary=" + job.getSalary() + ", salaryCurrency=" + job.getSalaryCurrency() + "]"));
		log.debug("updateJob(jobDTO={}): point → {}", jobDTO, point);
		
		modelMapperService.getNonNullModelMapper().map(jobDTO, job);
		
		dao.save(job);
		log.info("updateJob(jobDTO)={}: save query executed in {} ms", jobDTO, (System.currentTimeMillis() - start));
		log.debug("<<< Exiting updateJob(jobDTO={})", jobDTO);
	}
	
	@Transactional
	public void updateLocation(String jobId, LocationDTO location)
	{
		log.debug(">>> Entering updateLocation(jobId={},location={})", jobId, location);
		long start = System.currentTimeMillis();
		Optional<Job> optJob = dao.findById(jobId);
		
		if (!optJob.isPresent()) {
			log.debug("updateLocation(jobId={},location={}): optJob → {}", jobId, location, optJob);
			log.info("updateLocation(jobId,location)={},{}: find query executed in {} ms", jobId, location, (System.currentTimeMillis() - start));
			return;
		}

		Job job = optJob.get();
		Point point = new Point(location.getLongitude(), location.getLatitude());
		log.debug("updateLocation(jobId={},location={}): job → {}", jobId, location, job);
		log.debug("updateLocation(jobId={},location={}): point → {}", jobId, location, point);
		
		job.setPoint(point);
		
		dao.save(job);
		log.info("updateLocation(jobId,location)={},{}: save query executed in {} ms", jobId, location, (System.currentTimeMillis() - start));
		log.debug("<<< Exiting updateLocation(jobId={},location={})", jobId, location);
	}

	// --- Error simulation: NumberFormatException ---
	public String parseJobBudget(String rawBudget)
	{
		log.debug(">>> Entering parseJobBudget(rawBudget={})", rawBudget);
		try {
			String normalized = rawBudget.trim().toUpperCase();
			int dash = normalized.indexOf('-');
			String currency = dash >= 0 ? normalized.substring(dash + 1) : "USD";
			String amount = dash >= 0 ? normalized.substring(0, dash) : normalized;
			int multiplier = 1;
			if (amount.endsWith("K")) {
				multiplier = 1000;
				amount = amount.substring(0, amount.length() - 1);
			}
			int budget = Integer.parseInt(amount) * multiplier;
			return "budget=" + budget + " " + currency;
		} catch (Exception e) {
			log.error("parseJobBudget(rawBudget={}): failed to parse job budget amount - {}", rawBudget, e.getMessage(), e);
			String result = "parseJobBudget failed: " + e.getMessage();
			log.info("<<< Exiting parseJobBudget(rawBudget={}) -> {}", rawBudget, result);
			return result;
		}
	}

	// Number of jobs posted under one contact email, optionally only those with a proposal.
	public long countJobsByContactEmail(String contactEmail, boolean withProposalsOnly)
	{
		log.info(">>> Entering countJobsByContactEmail(contactEmail=<redacted>,withProposalsOnly={})", withProposalsOnly);
		if (contactEmail == null || contactEmail.isBlank()) {
			return 0;
		}
		long start = System.currentTimeMillis();
		List<Job> jobs = dao.findByContactEmail(contactEmail);
		log.info("countJobsByContactEmail(contactEmail,withProposalsOnly)=<redacted>,{}: find query executed in {} ms", withProposalsOnly, (System.currentTimeMillis() - start));
		log.debug("countJobsByContactEmail(contactEmail=<redacted>,withProposalsOnly={}): jobs → {}", withProposalsOnly, jobs);
		long count = 0;
		for (Job job : jobs) {
			if (!withProposalsOnly || !proposalService.findByJobId(job.getJobId()).isEmpty()) {
				count++;
			}
		}
		log.debug("countJobsByContactEmail(contactEmail=<redacted>,withProposalsOnly={}): count → {}", withProposalsOnly, count);
		log.info("<<< Exiting countJobsByContactEmail(contactEmail=<redacted>,withProposalsOnly={})", withProposalsOnly);
		return count;
	}
}
